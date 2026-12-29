package com.agrimarket.product.service;

import com.agrimarket.common.exception.BusinessException;
import com.agrimarket.common.security.AuthenticatedUser;
import com.agrimarket.product.dto.ProductDtos.ProductRequest;
import com.agrimarket.product.entity.Category;
import com.agrimarket.product.entity.Product;
import com.agrimarket.product.entity.ProductImage;
import com.agrimarket.product.repository.CategoryRepository;
import com.agrimarket.product.repository.ProductRepository;
import com.agrimarket.product.repository.ProductTranslationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock private ProductRepository productRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private ProductTranslationRepository translationRepository;
    @Mock private KafkaTemplate<String, Object> kafkaTemplate;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository, categoryRepository, translationRepository, kafkaTemplate);
    }

    @Test
    void createProduct_shouldRequireFarmerConfirmation() {
        AuthenticatedUser farmer = new AuthenticatedUser(2L, "ramesh@agrimarket.in", "FARMER", "Ramesh");
        ProductRequest req = ProductRequest.builder()
                .categoryId(1L)
                .name("Organic Rice")
                .variety("BPT 5204")
                .grade("Grade A")
                .unit("kg")
                .packWeightKg(BigDecimal.valueOf(25))
                .description("Aged paddy rice")
                .originState("Andhra Pradesh")
                .originDistrict("East Godavari")
                .farmerConfirmedDetails(false)
                .build();

        BusinessException ex = assertThrows(BusinessException.class, () -> productService.createProduct(farmer, req));
        assertEquals("CONFIRMATION_REQUIRED", ex.getErrorCode());
    }

    @Test
    void createProduct_shouldPersistAndReturnProduct() {
        AuthenticatedUser farmer = new AuthenticatedUser(2L, "ramesh@agrimarket.in", "FARMER", "Ramesh");
        Category cat = Category.builder().id(1L).name("Grains & Cereals").slug("grains").build();
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(cat));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
            Product p = inv.getArgument(0);
            p.setId(101L);
            return p;
        });

        ProductRequest req = ProductRequest.builder()
                .categoryId(1L)
                .name("Organic Rice")
                .variety("BPT 5204")
                .grade("Grade A")
                .unit("kg")
                .packWeightKg(BigDecimal.valueOf(25))
                .description("Aged paddy rice")
                .originState("Andhra Pradesh")
                .originDistrict("East Godavari")
                .farmerConfirmedDetails(true)
                .build();

        Product saved = productService.createProduct(farmer, req);
        assertEquals(101L, saved.getId());
        assertEquals("APPROVED", saved.getListingStatus());
    }

    @Test
    void loadImage_shouldRejectPathTraversalInputs() {
        for (String malicious : new String[]{"../secret.txt", "sub/file.jpg", "..\\win.ini", "img\0.jpg", "  ", null}) {
            BusinessException ex = assertThrows(BusinessException.class, () -> productService.loadImage(malicious));
            assertEquals("INVALID_FILENAME", ex.getErrorCode());
        }
    }

    @Test
    void updateProduct_ownerFarmerCanEditAndSyncsPrimaryImageWhilePreservingOthers() {
        AuthenticatedUser owner = new AuthenticatedUser(2L, "ramesh@agrimarket.in", "FARMER", "Ramesh");
        Category oldCat = Category.builder().id(1L).name("Grains").build();
        Category newCat = Category.builder().id(2L).name("Pulses").build();
        ProductImage oldPrimary = ProductImage.builder().id(10L).imageUrl("/api/products/images/old.jpg").primaryImage(true).build();
        ProductImage secondary = ProductImage.builder().id(11L).imageUrl("/api/products/images/side.png").primaryImage(false).build();
        Product existing = Product.builder()
                .id(55L)
                .farmerId(2L)
                .farmerName("Ramesh")
                .category(oldCat)
                .name("Old Name")
                .variety("Old Variety")
                .grade("Grade B")
                .unit("kg")
                .packWeightKg(BigDecimal.valueOf(25))
                .description("Old description")
                .originState("Andhra Pradesh")
                .originDistrict("Guntur")
                .primaryImageUrl("/api/products/images/old.jpg")
                .images(new ArrayList<>(List.of(oldPrimary, secondary)))
                .listingStatus("APPROVED")
                .build();

        when(productRepository.findById(55L)).thenReturn(Optional.of(existing));
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(newCat));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductRequest req = ProductRequest.builder()
                .categoryId(2L)
                .name("Guntur Toor Dal")
                .variety("Desi")
                .grade("Grade A")
                .unit("quintal")
                .packWeightKg(BigDecimal.valueOf(50))
                .description("Updated farm-milled description")
                .originState("Telangana")
                .originDistrict("Warangal")
                .organicClaimed(true)
                .organicCertificationNumber("ORG-123")
                .farmerConfirmedDetails(true)
                .primaryImageUrl("/api/products/images/new.png")
                .build();

        Product updated = productService.updateProduct(55L, owner, req);
        assertEquals("Guntur Toor Dal", updated.getName());
        assertEquals("Pulses", updated.getCategory().getName());
        assertEquals("quintal", updated.getUnit());
        assertEquals("Telangana", updated.getOriginState());
        assertEquals("/api/products/images/new.png", updated.getPrimaryImageUrl());
        assertEquals(3, updated.getImages().size());
        assertFalse(oldPrimary.isPrimaryImage());
        assertFalse(secondary.isPrimaryImage());
        assertTrue(updated.getImages().stream()
                .anyMatch(img -> "/api/products/images/new.png".equals(img.getImageUrl()) && img.isPrimaryImage()));
    }

    @Test
    void updateProduct_differentFarmerIsRejectedWith403NotProductOwner() {
        AuthenticatedUser otherFarmer = new AuthenticatedUser(99L, "other@agrimarket.in", "FARMER", "Other");
        Product existing = Product.builder()
                .id(55L)
                .farmerId(2L)
                .name("Owned Product")
                .build();
        when(productRepository.findById(55L)).thenReturn(Optional.of(existing));

        ProductRequest req = ProductRequest.builder()
                .categoryId(1L).name("Hijacked").variety("V").grade("Grade A")
                .unit("kg").packWeightKg(BigDecimal.TEN).description("desc")
                .originState("AP").originDistrict("Guntur").farmerConfirmedDetails(true)
                .build();

        BusinessException ex = assertThrows(BusinessException.class, () -> productService.updateProduct(55L, otherFarmer, req));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        assertEquals("NOT_PRODUCT_OWNER", ex.getErrorCode());
    }

    @Test
    void updateProduct_adminCanEditAnyFarmersProduct() {
        AuthenticatedUser admin = new AuthenticatedUser(1L, "admin@agrimarket.in", "ADMIN", "Admin");
        Category cat = Category.builder().id(1L).name("Grains").build();
        Product existing = Product.builder()
                .id(55L)
                .farmerId(2L)
                .category(cat)
                .name("Old Name")
                .images(new ArrayList<>())
                .build();
        when(productRepository.findById(55L)).thenReturn(Optional.of(existing));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(cat));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductRequest req = ProductRequest.builder()
                .categoryId(1L).name("Admin Corrected Name").variety("V1").grade("Grade A")
                .unit("kg").packWeightKg(BigDecimal.valueOf(20)).description("Corrected by admin")
                .originState("Andhra Pradesh").originDistrict("Krishna").farmerConfirmedDetails(true)
                .build();

        Product updated = productService.updateProduct(55L, admin, req);
        assertEquals("Admin Corrected Name", updated.getName());
    }
}
