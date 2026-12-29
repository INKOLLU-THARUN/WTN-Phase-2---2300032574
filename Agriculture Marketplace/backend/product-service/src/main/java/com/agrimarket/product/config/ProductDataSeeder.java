package com.agrimarket.product.config;

import com.agrimarket.product.entity.Category;
import com.agrimarket.product.entity.Product;
import com.agrimarket.product.repository.CategoryRepository;
import com.agrimarket.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ProductDataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {
        if (categoryRepository.count() == 0) {
            categoryRepository.saveAll(List.of(
                    Category.builder().name("Grains & Cereals").slug("grains-cereals").description("Rice, Wheat, Millets, Maize").iconName("grass").build(),
                    Category.builder().name("Pulses & Lentils").slug("pulses-lentils").description("Toor Dal, Moong, Chana, Urad").iconName("grain").build(),
                    Category.builder().name("Spices & Condiments").slug("spices").description("Turmeric, Chilli, Cardamom, Pepper").iconName("spa").build(),
                    Category.builder().name("Fresh Fruits").slug("fruits").description("Mangoes, Pomegranates, Bananas, Apples").iconName("eco").build(),
                    Category.builder().name("Fresh Vegetables").slug("vegetables").description("Onions, Tomatoes, Potatoes, Leafy Greens").iconName("yard").build(),
                    Category.builder().name("Oilseeds & Cash Crops").slug("oilseeds").description("Soybean, Groundnut, Mustard, Cotton").iconName("agriculture").build()
            ));
        }

        if (productRepository.count() == 0) {
            Category grains = categoryRepository.findBySlug("grains-cereals").orElseThrow();
            Category spices = categoryRepository.findBySlug("spices").orElseThrow();
            Category fruits = categoryRepository.findBySlug("fruits").orElseThrow();
            Category pulses = categoryRepository.findBySlug("pulses-lentils").orElseThrow();
            Category veg = categoryRepository.findBySlug("vegetables").orElseThrow();

            productRepository.saveAll(List.of(
                    Product.builder()
                            .farmerId(2L).farmerName("Ramesh Reddy").category(grains)
                            .name("Organic Sona Masoori Rice").variety("BPT 5204 Aged").grade("Grade A")
                            .unit("kg").packWeightKg(BigDecimal.valueOf(25))
                            .description("Naturally aged 12-month Sona Masoori rice grown in Godavari delta alluvial soil without synthetic pesticides.")
                            .originState("Andhra Pradesh").originDistrict("East Godavari")
                            .organicClaimed(true).organicCertificationNumber("IND-ORG-AP-2026-441")
                            .farmerConfirmedDetails(true).active(true).listingStatus("APPROVED")
                            .primaryImageUrl("https://images.unsplash.com/photo-1586201375761-83865001e31c?auto=format&fit=crop&w=800&q=80")
                            .build(),
                    Product.builder()
                            .farmerId(3L).farmerName("Lakshmi Devi").category(grains)
                            .name("1121 Steam Basmati Rice").variety("1121 Extra Long").grade("Export Quality")
                            .unit("kg").packWeightKg(BigDecimal.valueOf(50))
                            .description("Extra-long slender grain Basmati rice harvested in Ludhiana with rich aroma and non-sticky elongation.")
                            .originState("Punjab").originDistrict("Ludhiana")
                            .organicClaimed(false)
                            .farmerConfirmedDetails(true).active(true).listingStatus("APPROVED")
                            .primaryImageUrl("https://images.unsplash.com/photo-1536304993881-ff6e9eefa2a6?auto=format&fit=crop&w=800&q=80")
                            .build(),
                    Product.builder()
                            .farmerId(3L).farmerName("Lakshmi Devi").category(grains)
                            .name("Sharbati Whole Wheat").variety("MP-306 Golden").grade("Grade A")
                            .unit("kg").packWeightKg(BigDecimal.valueOf(50))
                            .description("Sun-dried golden Sharbati wheat grains ideal for commercial flour mills and retail atta packs.")
                            .originState("Punjab").originDistrict("Ludhiana")
                            .organicClaimed(true).organicCertificationNumber("IND-ORG-PB-2026-109")
                            .farmerConfirmedDetails(true).active(true).listingStatus("APPROVED")
                            .primaryImageUrl("https://images.unsplash.com/photo-1574323347407-f5e1ad6d020b?auto=format&fit=crop&w=800&q=80")
                            .build(),
                    Product.builder()
                            .farmerId(2L).farmerName("Ramesh Reddy").category(spices)
                            .name("Guntur Sannam Red Chilli").variety("S4 Teja Grade").grade("Export Quality")
                            .unit("kg").packWeightKg(BigDecimal.valueOf(20))
                            .description("High-pungency sun-cured Guntur red chillies with vibrant natural colour and low moisture.")
                            .originState("Andhra Pradesh").originDistrict("Guntur")
                            .organicClaimed(false)
                            .farmerConfirmedDetails(true).active(true).listingStatus("APPROVED")
                            .primaryImageUrl("https://images.unsplash.com/photo-1588252303782-cb80119abd6d?auto=format&fit=crop&w=800&q=80")
                            .build(),
                    Product.builder()
                            .farmerId(2L).farmerName("Ramesh Reddy").category(fruits)
                            .name("Banganapalli Mangoes").variety("GI Tagged Benishan").grade("Grade A")
                            .unit("kg").packWeightKg(BigDecimal.valueOf(10))
                            .description("Carbide-free, naturally ripened Banganapalli mangoes packed in ventilated 10 kg crates.")
                            .originState("Andhra Pradesh").originDistrict("Krishna")
                            .organicClaimed(true).organicCertificationNumber("IND-ORG-AP-2026-882")
                            .farmerConfirmedDetails(true).active(true).listingStatus("APPROVED")
                            .primaryImageUrl("https://images.unsplash.com/photo-1553279768-865429fa0078?auto=format&fit=crop&w=800&q=80")
                            .build(),
                    Product.builder()
                            .farmerId(3L).farmerName("Lakshmi Devi").category(pulses)
                            .name("Unpolished Toor Dal (Arhar)").variety("Desi Pigeon Pea").grade("Grade A")
                            .unit("kg").packWeightKg(BigDecimal.valueOf(25))
                            .description("Farm-milled unpolished Toor Dal retaining natural protein and aroma without artificial oil polish.")
                            .originState("Punjab").originDistrict("Patiala")
                            .organicClaimed(false)
                            .farmerConfirmedDetails(true).active(true).listingStatus("APPROVED")
                            .primaryImageUrl("https://images.unsplash.com/photo-1585996746273-4f1fa43d7b9b?auto=format&fit=crop&w=800&q=80")
                            .build(),
                    Product.builder()
                            .farmerId(2L).farmerName("Ramesh Reddy").category(veg)
                            .name("Nasik Red Onions").variety("N-53 Cured").grade("Grade A")
                            .unit("kg").packWeightKg(BigDecimal.valueOf(50))
                            .description("Well-cured medium-to-large red onions packed in breathable mesh sacks for interstate transit.")
                            .originState("Maharashtra").originDistrict("Nashik")
                            .organicClaimed(false)
                            .farmerConfirmedDetails(true).active(true).listingStatus("APPROVED")
                            .primaryImageUrl("https://images.unsplash.com/photo-1618512496248-a07fe83aa8cb?auto=format&fit=crop&w=800&q=80")
                            .build()
            ));
        }
    }
}
