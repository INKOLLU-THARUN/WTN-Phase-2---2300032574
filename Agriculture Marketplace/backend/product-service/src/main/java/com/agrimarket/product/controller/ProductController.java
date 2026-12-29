package com.agrimarket.product.controller;

import com.agrimarket.common.dto.ApiResponse;
import com.agrimarket.common.security.AuthenticatedUser;
import com.agrimarket.product.dto.ProductDtos.*;
import com.agrimarket.product.entity.Category;
import com.agrimarket.product.entity.Product;
import com.agrimarket.product.entity.ProductTranslation;
import com.agrimarket.product.service.ProductService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@Tag(name = "Products", description = "Agricultural product catalog, farmer listings, image upload, and review")
public class ProductController {

    private final ProductService productService;

    @GetMapping("/api/categories")
    public ApiResponse<List<Category>> getCategories() {
        return ApiResponse.ok(productService.getAllCategories());
    }

    @GetMapping("/api/products")
    public ApiResponse<List<Product>> searchProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String grade,
            @RequestParam(defaultValue = "false") boolean organicOnly) {
        return ApiResponse.ok(productService.searchProducts(keyword, categoryId, state, grade, organicOnly));
    }

    @GetMapping("/api/products/{id}")
    public ApiResponse<Product> getProduct(@PathVariable Long id) {
        return ApiResponse.ok(productService.getProduct(id));
    }

    @GetMapping("/api/products/farmer/my-listings")
    @PreAuthorize("hasRole('FARMER')")
    public ApiResponse<List<Product>> myListings(@AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.ok(productService.getFarmerProducts(user.getUserId()));
    }

    @PostMapping("/api/products")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse<Product>> createProduct(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Product listing published", productService.createProduct(user, request)));
    }

    @PutMapping("/api/products/{id}")
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    public ApiResponse<Product> updateProduct(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody ProductRequest request) {
        return ApiResponse.ok("Product updated", productService.updateProduct(id, user, request));
    }

    @PostMapping(value = "/api/products/upload-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    public ApiResponse<Map<String, String>> uploadImage(@RequestPart("file") MultipartFile file) {
        String url = productService.storeImage(file);
        return ApiResponse.ok("Image uploaded", Map.of("imageUrl", url));
    }

    @GetMapping("/api/products/images/{filename}")
    public ResponseEntity<byte[]> getImage(@PathVariable String filename) {
        String lower = filename.toLowerCase();
        MediaType mediaType = MediaType.IMAGE_JPEG;
        if (lower.endsWith(".png")) {
            mediaType = MediaType.IMAGE_PNG;
        } else if (lower.endsWith(".webp")) {
            mediaType = MediaType.parseMediaType("image/webp");
        }
        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(productService.loadImage(filename));
    }

    @GetMapping("/api/products/{id}/translations")
    public ApiResponse<List<ProductTranslation>> getTranslations(@PathVariable Long id) {
        return ApiResponse.ok(productService.getTranslations(id));
    }

    @PostMapping("/api/products/{id}/translations")
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    public ApiResponse<ProductTranslation> saveTranslation(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody ManualTranslationRequest request) {
        return ApiResponse.ok("Manual translation saved", productService.saveManualTranslation(id, user, request));
    }

    @GetMapping("/api/products/admin/reviews")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<Product>> getFlaggedOrPending() {
        return ApiResponse.ok(productService.getProductsNeedingReview());
    }

    @PatchMapping("/api/products/admin/{id}/review")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Product> adminReview(
            @PathVariable Long id,
            @Valid @RequestBody AdminReviewRequest request) {
        return ApiResponse.ok("Listing review recorded", productService.adminReviewProduct(id, request));
    }
}
