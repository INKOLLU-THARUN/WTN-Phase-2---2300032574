package com.agrimarket.product.service;

import com.agrimarket.common.events.KafkaTopics;
import com.agrimarket.common.events.MarketplaceEvents.ProductEvent;
import com.agrimarket.common.exception.BusinessException;
import com.agrimarket.common.exception.ResourceNotFoundException;
import com.agrimarket.common.security.AuthenticatedUser;
import com.agrimarket.product.dto.ProductDtos.*;
import com.agrimarket.product.entity.Category;
import com.agrimarket.product.entity.Product;
import com.agrimarket.product.entity.ProductImage;
import com.agrimarket.product.entity.ProductTranslation;
import com.agrimarket.product.repository.CategoryRepository;
import com.agrimarket.product.repository.ProductRepository;
import com.agrimarket.product.repository.ProductTranslationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private static final Set<String> ALLOWED_MIME_TYPES = Set.of("image/jpeg", "image/png", "image/webp");
    private static final long MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024;

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductTranslationRepository translationRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.upload-dir:uploads/products}")
    private String uploadDir;

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public List<Product> searchProducts(String keyword, Long categoryId, String state, String grade, boolean organicOnly) {
        String kw = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        String st = (state == null || state.isBlank()) ? null : state.trim();
        String gr = (grade == null || grade.isBlank()) ? null : grade.trim();
        return productRepository.searchProducts(kw, categoryId, st, gr, organicOnly);
    }

    public Product getProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));
    }

    public List<Product> getFarmerProducts(Long farmerId) {
        return productRepository.findByFarmerIdOrderByCreatedAtDesc(farmerId);
    }

    public List<Product> getProductsNeedingReview() {
        return productRepository.findByListingStatusInOrderByUpdatedAtDesc(
                List.of("PENDING_REVIEW", "FLAGGED", "CORRECTION_REQUIRED"));
    }

    @Transactional
    public Product createProduct(AuthenticatedUser farmer, ProductRequest req) {
        if (!Boolean.TRUE.equals(req.getFarmerConfirmedDetails())) {
            throw new BusinessException("Farmer must review and manually confirm all product details before publishing",
                    HttpStatus.BAD_REQUEST, "CONFIRMATION_REQUIRED");
        }
        Category category = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + req.getCategoryId()));

        Product product = Product.builder()
                .farmerId(farmer.getUserId())
                .farmerName(farmer.getFullName() != null ? farmer.getFullName() : farmer.getEmail())
                .category(category)
                .name(req.getName().trim())
                .variety(req.getVariety().trim())
                .grade(req.getGrade().trim())
                .unit(req.getUnit().trim())
                .packWeightKg(req.getPackWeightKg())
                .description(req.getDescription().trim())
                .originState(req.getOriginState().trim())
                .originDistrict(req.getOriginDistrict().trim())
                .organicClaimed(req.isOrganicClaimed())
                .organicCertificationNumber(req.getOrganicCertificationNumber())
                .farmerConfirmedDetails(true)
                .active(true)
                .listingStatus("APPROVED")
                .primaryImageUrl(req.getPrimaryImageUrl())
                .build();

        if (req.getPrimaryImageUrl() != null && !req.getPrimaryImageUrl().isBlank()) {
            product.getImages().add(ProductImage.builder()
                    .product(product)
                    .imageUrl(req.getPrimaryImageUrl())
                    .primaryImage(true)
                    .build());
        }

        product = productRepository.save(product);
        publishProductEvent(KafkaTopics.PRODUCT_CREATED, product, req);
        return product;
    }

    @Transactional
    public Product updateProduct(Long productId, AuthenticatedUser farmer, ProductRequest req) {
        Product product = getProduct(productId);
        if (!product.getFarmerId().equals(farmer.getUserId()) && !"ADMIN".equals(farmer.getRole())) {
            throw new BusinessException("You can only modify your own listings", HttpStatus.FORBIDDEN, "NOT_PRODUCT_OWNER");
        }
        Category category = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        product.setCategory(category);
        product.setName(req.getName().trim());
        product.setVariety(req.getVariety().trim());
        product.setGrade(req.getGrade().trim());
        product.setUnit(req.getUnit().trim());
        product.setPackWeightKg(req.getPackWeightKg());
        product.setDescription(req.getDescription().trim());
        product.setOriginState(req.getOriginState().trim());
        product.setOriginDistrict(req.getOriginDistrict().trim());
        product.setOrganicClaimed(req.isOrganicClaimed());
        product.setOrganicCertificationNumber(req.getOrganicCertificationNumber());
        if (req.getPrimaryImageUrl() != null && !req.getPrimaryImageUrl().isBlank()) {
            String newImageUrl = req.getPrimaryImageUrl().trim();
            String currentImageUrl = product.getPrimaryImageUrl();
            product.setPrimaryImageUrl(newImageUrl);
            if (!newImageUrl.equals(currentImageUrl)) {
                boolean matchedExisting = false;
                for (ProductImage img : product.getImages()) {
                    if (newImageUrl.equals(img.getImageUrl())) {
                        img.setPrimaryImage(true);
                        matchedExisting = true;
                    } else {
                        img.setPrimaryImage(false);
                    }
                }
                if (!matchedExisting) {
                    product.getImages().add(ProductImage.builder()
                            .product(product)
                            .imageUrl(newImageUrl)
                            .primaryImage(true)
                            .build());
                }
            }
        }
        if ("CORRECTION_REQUIRED".equals(product.getListingStatus())) {
            product.setListingStatus("PENDING_REVIEW");
        }

        product = productRepository.save(product);
        publishProductEvent(KafkaTopics.PRODUCT_UPDATED, product, req);
        return product;
    }

    @Transactional
    public Product adminReviewProduct(Long productId, AdminReviewRequest req) {
        Product product = getProduct(productId);
        product.setListingStatus(req.getListingStatus());
        product.setReviewNotes(req.getReviewNotes());
        return productRepository.save(product);
    }

    @Transactional
    public ProductTranslation saveManualTranslation(Long productId, AuthenticatedUser user, ManualTranslationRequest req) {
        Product product = getProduct(productId);
        if (!product.getFarmerId().equals(user.getUserId()) && !"ADMIN".equals(user.getRole())) {
            throw new BusinessException("Only the farmer or admin can save manual translations", HttpStatus.FORBIDDEN, "FORBIDDEN");
        }
        ProductTranslation translation = translationRepository
                .findByProductIdAndLanguageCode(productId, req.getLanguageCode())
                .orElse(ProductTranslation.builder()
                        .productId(productId)
                        .languageCode(req.getLanguageCode())
                        .build());
        translation.setTranslatedName(req.getTranslatedName());
        translation.setTranslatedDescription(req.getTranslatedDescription());
        return translationRepository.save(translation);
    }

    public List<ProductTranslation> getTranslations(Long productId) {
        return translationRepository.findByProductId(productId);
    }

    public String storeImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Image file cannot be empty");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new BusinessException("Image file size exceeds 5 MB limit");
        }
        if (!ALLOWED_MIME_TYPES.contains(file.getContentType())) {
            throw new BusinessException("Only JPEG, PNG, and WebP images are permitted");
        }
        try {
            Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(dir);
            String ext = switch (file.getContentType()) {
                case "image/png" -> ".png";
                case "image/webp" -> ".webp";
                default -> ".jpg";
            };
            String filename = UUID.randomUUID() + ext;
            Files.copy(file.getInputStream(), dir.resolve(filename));
            return "/api/products/images/" + filename;
        } catch (IOException ex) {
            throw new BusinessException("Failed to store product image", HttpStatus.INTERNAL_SERVER_ERROR, "UPLOAD_FAILED");
        }
    }

    public byte[] loadImage(String filename) {
        if (filename == null || filename.isBlank()
                || filename.contains("..") || filename.contains("/") || filename.contains("\\")
                || filename.indexOf('\0') >= 0) {
            throw new BusinessException("Invalid filename", HttpStatus.BAD_REQUEST, "INVALID_FILENAME");
        }
        try {
            Path baseDir = Paths.get(uploadDir).toAbsolutePath().normalize().toRealPath();
            Path resolved = baseDir.resolve(filename).normalize();
            if (!resolved.startsWith(baseDir) || !Files.exists(resolved)) {
                throw new ResourceNotFoundException("Image not found");
            }
            Path realFile = resolved.toRealPath();
            if (!realFile.startsWith(baseDir) || !Files.isRegularFile(realFile)) {
                throw new BusinessException("Invalid filename", HttpStatus.BAD_REQUEST, "INVALID_FILENAME");
            }
            return Files.readAllBytes(realFile);
        } catch (BusinessException ex) {
            throw ex;
        } catch (IOException ex) {
            throw new ResourceNotFoundException("Image not found");
        }
    }

    private void publishProductEvent(String topic, Product product, ProductRequest req) {
        try {
            ProductEvent event = ProductEvent.builder()
                    .productId(product.getId())
                    .farmerId(product.getFarmerId())
                    .name(product.getName())
                    .categoryName(product.getCategory().getName())
                    .variety(product.getVariety())
                    .grade(product.getGrade())
                    .unit(product.getUnit())
                    .originState(product.getOriginState())
                    .description(product.getDescription())
                    .organicClaimed(product.isOrganicClaimed())
                    .basePrice(req.getReferenceSellingPrice())
                    .availableQuantity(req.getInitialStockQuantity())
                    .build();
            kafkaTemplate.send(topic, String.valueOf(product.getId()), event);
        } catch (Exception ex) {
            log.warn("Failed to publish {} for product {}: {}", topic, product.getId(), ex.getMessage());
        }
    }
}
