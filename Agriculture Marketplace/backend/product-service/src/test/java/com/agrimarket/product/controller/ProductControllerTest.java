package com.agrimarket.product.controller;

import com.agrimarket.product.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProductControllerTest {

    @Test
    void getImage_returnsMatchingContentTypeForPngWebpAndJpg() {
        ProductService productService = mock(ProductService.class);
        ProductController controller = new ProductController(productService);
        byte[] sample = new byte[]{1, 2, 3};

        when(productService.loadImage("a.png")).thenReturn(sample);
        when(productService.loadImage("b.webp")).thenReturn(sample);
        when(productService.loadImage("c.jpg")).thenReturn(sample);

        ResponseEntity<byte[]> png = controller.getImage("a.png");
        ResponseEntity<byte[]> webp = controller.getImage("b.webp");
        ResponseEntity<byte[]> jpg = controller.getImage("c.jpg");

        assertEquals(MediaType.IMAGE_PNG, png.getHeaders().getContentType());
        assertEquals(MediaType.parseMediaType("image/webp"), webp.getHeaders().getContentType());
        assertEquals(MediaType.IMAGE_JPEG, jpg.getHeaders().getContentType());
        assertArrayEquals(sample, png.getBody());
    }
}
