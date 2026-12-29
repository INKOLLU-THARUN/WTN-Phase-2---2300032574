package com.agrimarket.product.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "product_translations", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"productId", "languageCode"})
})
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class ProductTranslation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long productId;

    @Column(nullable = false, length = 10)
    private String languageCode;

    @Column(nullable = false, length = 160)
    private String translatedName;

    @Column(nullable = false, length = 1000)
    private String translatedDescription;
}
