package com.agrimarket.ai.service;

import com.agrimarket.ai.dto.AiDtos.*;
import com.agrimarket.ai.entity.AIListingReview;
import com.agrimarket.ai.repository.AIListingReviewRepository;
import com.agrimarket.common.events.KafkaTopics;
import com.agrimarket.common.events.MarketplaceEvents.ListingErrorEvent;
import com.agrimarket.common.events.MarketplaceEvents.ProductEvent;
import com.agrimarket.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiAgentService {

    private static final Set<String> VALID_UNITS = Set.of("kg", "quintal", "ton", "crate");
    private static final String AGRI_ADVISORY_DISCLAIMER =
            "Advisory guidance only. Consult your local Krishi Vigyan Kendra (KVK) or a qualified agronomist before applying chemicals or making major crop decisions.";

    private final AIListingReviewRepository reviewRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final LlmClient llmClient;

    public ListingAssistResponse suggestListingDetails(ListingAssistRequest req) {
        String hint = ((req.getImageFilename() != null ? req.getImageFilename() : "")
                + " " + (req.getFarmerNotes() != null ? req.getFarmerNotes() : "")).toLowerCase(Locale.ROOT);
        String state = req.getState() != null && !req.getState().isBlank() ? req.getState() : "India";

        String fallbackNotes = req.getFarmerNotes() != null ? req.getFarmerNotes().trim() : "";
        String name = !fallbackNotes.isEmpty() ? fallbackNotes : "Fresh Farm Agricultural Produce";
        String category = "Grains & Cereals";
        String variety = "Standard Farm Variety";
        String storage = "Store in cool, dry, ventilated sacks away from direct moisture.";

        if (hint.contains("rice") || hint.contains("paddy") || hint.contains("basmati") || hint.contains("sona")) {
            name = hint.contains("basmati") ? "1121 Aromatic Basmati Rice" : "Aged Sona Masoori Rice";
            category = "Grains & Cereals";
            variety = hint.contains("basmati") ? "1121 Steam" : "BPT 5204";
        } else if (hint.contains("wheat") || hint.contains("atta")) {
            name = "Sharbati Golden Wheat";
            category = "Grains & Cereals";
            variety = "MP-306 Sharbati";
        } else if (hint.contains("chilli") || hint.contains("turmeric") || hint.contains("spice")) {
            name = hint.contains("turmeric") ? "High-Curcumin Finger Turmeric" : "Guntur Sannam Red Chilli";
            category = "Spices & Condiments";
            variety = hint.contains("turmeric") ? "Lakadong / Salem" : "S4 Teja";
        } else if (hint.contains("mango") || hint.contains("banana") || hint.contains("fruit")) {
            name = "Farm-Ripened Banganapalli Mangoes";
            category = "Fresh Fruits";
            variety = "Benishan GI";
            storage = "Pack in ventilated corrugated crates; keep at 12-14°C for interstate transit.";
        } else if (hint.contains("onion") || hint.contains("tomato") || hint.contains("potato")) {
            name = "Cured Nasik Red Onions";
            category = "Fresh Vegetables";
            variety = "N-53";
        } else if (hint.contains("dal") || hint.contains("toor") || hint.contains("lentil")) {
            name = "Unpolished Desi Toor Dal";
            category = "Pulses & Lentils";
            variety = "Arhar Farm-Milled";
        }

        String desc = String.format(
                "Freshly harvested %s (%s) sourced directly from farmers in %s. Cleaned and graded for wholesale, retail, and household buyers.",
                name, variety, state);

        if (llmClient.isConfigured()) {
            String lang = normalizeLanguage(req.getPreferredLanguage());
            String systemPrompt = "You write concise, factual agricultural marketplace product descriptions. Reply in language code '" + lang + "'. Do not invent certifications, weights, or prices.";
            String userPrompt = "Write a 2-sentence listing description for: " + name + " (" + variety + "), state: " + state + ", farmer notes: " + (req.getFarmerNotes() != null ? req.getFarmerNotes() : "none");
            desc = llmClient.generateCompletion(systemPrompt, userPrompt).orElse(desc);
        }

        return ListingAssistResponse.builder()
                .suggestedName(name)
                .suggestedCategory(category)
                .suggestedVariety(variety)
                .suggestedDescription(desc)
                .storageTip(storage)
                .safetyDisclaimer("AI suggestions are advisory only. Farmer must manually confirm quantity, weight, grade, organic certification, and final selling price.")
                .build();
    }

    public MarketPriceAnalysisResponse analyzeMarketPrice(MarketPriceAnalysisRequest req) {
        String commodity = req.getCommodity() != null ? req.getCommodity().toLowerCase(Locale.ROOT) : "rice";
        BigDecimal min = BigDecimal.valueOf(34);
        BigDecimal modal = BigDecimal.valueOf(40);
        BigDecimal max = BigDecimal.valueOf(46);

        if (commodity.contains("basmati")) {
            min = BigDecimal.valueOf(62); modal = BigDecimal.valueOf(70); max = BigDecimal.valueOf(78);
        } else if (commodity.contains("wheat")) {
            min = BigDecimal.valueOf(27); modal = BigDecimal.valueOf(31); max = BigDecimal.valueOf(35);
        } else if (commodity.contains("chilli")) {
            min = BigDecimal.valueOf(155); modal = BigDecimal.valueOf(172); max = BigDecimal.valueOf(190);
        } else if (commodity.contains("mango")) {
            min = BigDecimal.valueOf(58); modal = BigDecimal.valueOf(70); max = BigDecimal.valueOf(85);
        } else if (commodity.contains("dal") || commodity.contains("toor")) {
            min = BigDecimal.valueOf(102); modal = BigDecimal.valueOf(115); max = BigDecimal.valueOf(128);
        } else if (commodity.contains("onion")) {
            min = BigDecimal.valueOf(20); modal = BigDecimal.valueOf(24); max = BigDecimal.valueOf(29);
        }

        String assessment = "Competitive with current reference mandi rates.";
        if (req.getFarmerProposedPrice() != null) {
            if (req.getFarmerProposedPrice().compareTo(max.multiply(BigDecimal.valueOf(1.25))) > 0) {
                assessment = "Your proposed price is significantly above reference mandi rates; buyers may prefer lower-priced interstate offers.";
            } else if (req.getFarmerProposedPrice().compareTo(min.multiply(BigDecimal.valueOf(0.75))) < 0) {
                assessment = "Your proposed price is well below reference mandi rates. Please verify you are covering production and packaging costs.";
            }
        }

        if (llmClient.isConfigured()) {
            String lang = normalizeLanguage(req.getPreferredLanguage());
            String systemPrompt = "You provide concise agricultural market-price commentary in language code '" + lang + "'. Never guarantee prices or advise auto-changing the farmer's price.";
            String userPrompt = "Commodity: " + req.getCommodity() + ", State: " + req.getState()
                    + ", Reference min/modal/max INR: " + min + "/" + modal + "/" + max
                    + ", Farmer proposed price: " + req.getFarmerProposedPrice();
            assessment = llmClient.generateCompletion(systemPrompt, userPrompt).orElse(assessment);
        }

        return MarketPriceAnalysisResponse.builder()
                .commodity(req.getCommodity())
                .state(req.getState())
                .benchmarkSource("AGMARKNET / eNAM Reference Benchmark (Simulated)")
                .marketMinPrice(min)
                .marketModalPrice(modal)
                .marketMaxPrice(max)
                .suggestedSellingPrice(modal)
                .pricingAssessment(assessment)
                .farmerControlNotice("Farmer retains 100% final control over selling price. AI never auto-updates prices.")
                .build();
    }

    public ListingValidationResponse validateListing(ListingValidationRequest req) {
        List<String> issues = new ArrayList<>();
        String severity = "OK";

        if (req.getDescription() == null || req.getDescription().trim().length() < 20) {
            issues.add("Product description is missing or too short (minimum 20 characters recommended).");
            severity = "MEDIUM";
        }
        if (req.getUnit() == null || !VALID_UNITS.contains(req.getUnit().trim().toLowerCase(Locale.ROOT))) {
            issues.add("Unrecognized unit '" + req.getUnit() + "'. Standard units: kg, quintal, ton, crate.");
            severity = "MEDIUM";
        }
        if (req.getQuantity() != null && req.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            issues.add("Available quantity must be greater than zero.");
            severity = "HIGH";
        }
        if (req.getPrice() != null && (req.getPrice().compareTo(BigDecimal.valueOf(2)) < 0
                || req.getPrice().compareTo(BigDecimal.valueOf(5000)) > 0)) {
            issues.add("Selling price (₹" + req.getPrice() + ") looks unusually extreme — flagged for admin check without auto-rejection.");
            severity = "HIGH";
        }
        if (req.isOrganicClaimed() && (req.getOrganicCertificationNumber() == null || req.getOrganicCertificationNumber().isBlank())) {
            issues.add("Organic certification claimed without providing a certification / NPOP reference number.");
            if ("OK".equals(severity)) severity = "MEDIUM";
        }

        String joined = issues.isEmpty() ? "No listing anomalies detected." : String.join(" ", issues);
        String correctionDraft = issues.isEmpty()
                ? "Listing looks complete."
                : "Dear Farmer, please review your listing '" + req.getName() + "': " + joined
                  + " Kindly update the details in your Farmer Dashboard.";

        return ListingValidationResponse.builder()
                .severity(severity)
                .issues(issues)
                .suggestedCorrectionMessage(correctionDraft)
                .requiresAdminReview(!issues.isEmpty())
                .build();
    }

    @KafkaListener(topics = {KafkaTopics.PRODUCT_CREATED, KafkaTopics.PRODUCT_UPDATED}, groupId = "ai-agent-service-group")
    @Transactional
    public void onProductEvent(ProductEvent event) {
        ListingValidationResponse res = validateListing(ListingValidationRequest.builder()
                .productId(event.getProductId())
                .farmerId(event.getFarmerId())
                .name(event.getName())
                .categoryName(event.getCategoryName())
                .description(event.getDescription())
                .unit(event.getUnit())
                .price(event.getBasePrice())
                .quantity(event.getAvailableQuantity())
                .organicClaimed(event.isOrganicClaimed())
                .build());

        if (res.isRequiresAdminReview()) {
            AIListingReview saved = reviewRepository.save(AIListingReview.builder()
                    .productId(event.getProductId())
                    .farmerId(event.getFarmerId())
                    .productName(event.getName())
                    .severity(res.getSeverity())
                    .detectedIssues(String.join("; ", res.getIssues()))
                    .suggestedCorrectionMessage(res.getSuggestedCorrectionMessage())
                    .adminStatus("PENDING_ADMIN_REVIEW")
                    .build());

            try {
                kafkaTemplate.send(KafkaTopics.LISTING_ERROR_DETECTED, String.valueOf(event.getProductId()),
                        ListingErrorEvent.builder()
                                .reviewId(saved.getId())
                                .productId(event.getProductId())
                                .farmerId(event.getFarmerId())
                                .productName(event.getName())
                                .severity(res.getSeverity())
                                .detectedIssues(saved.getDetectedIssues())
                                .suggestedCorrectionMessage(saved.getSuggestedCorrectionMessage())
                                .build());
            } catch (Exception ex) {
                log.warn("Could not publish ListingErrorEvent: {}", ex.getMessage());
            }
        }
    }

    public List<AIListingReview> getAllReviews() {
        return reviewRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public AIListingReview decideReview(Long reviewId, AdminReviewDecisionRequest req) {
        AIListingReview review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("AI Review not found: " + reviewId));
        review.setAdminStatus(req.getAdminStatus());
        review.setAdminNotes(req.getAdminNotes());
        return reviewRepository.save(review);
    }

    public SupportChatResponse customerSupport(SupportChatRequest req) {
        String lang = normalizeLanguage(req.getPreferredLanguage());
        String role = req.getUserRole() != null && !req.getUserRole().isBlank() ? req.getUserRole() : "GUEST";
        String query = req.getQuery() != null ? req.getQuery().trim() : "";

        if (llmClient.isConfigured() && !query.isBlank()) {
            String systemPrompt = "You are AgriBharat's agricultural marketplace assistant for India (user role: " + role + "). "
                    + "Respond concisely in language code '" + lang + "' when supported by the model, otherwise clearly in English. "
                    + "Help with crop selection (state/season), pest and disease prevention (recommend consulting local KVK/agronomist — never prescribe unsupported chemical dosages), "
                    + "balanced NPK/organic fertilizer guidance, market pricing principles (farmers retain final price control), interstate logistics, and payments. "
                    + "Never guarantee yields, market prices, or outcomes. Stay strictly within agricultural and marketplace topics.";
            var llmReply = llmClient.generateCompletion(systemPrompt, query);
            if (llmReply.isPresent()) {
                return SupportChatResponse.builder()
                        .reply(llmReply.get())
                        .mode("LLM_PROVIDER")
                        .providerUsed(llmClient.getModel())
                        .advisoryDisclaimer(AGRI_ADVISORY_DISCLAIMER)
                        .build();
            }
        }

        String q = query.toLowerCase(Locale.ROOT);
        String reply;
        if (q.contains("crop") || q.contains("sow") || q.contains("season") || q.contains("kharif") || q.contains("rabi")) {
            reply = "Crop selection depends on your state, soil type, irrigation, and season: Kharif (monsoon) commonly suits paddy, maize, cotton, and pulses; Rabi (winter) suits wheat, gram, and mustard; Zaid (summer) suits short-duration vegetables and gourds. Confirm local seed varieties with your district KVK before sowing.";
        } else if (q.contains("pest") || q.contains("disease") || q.contains("blight") || q.contains("fungus") || q.contains("insect")) {
            reply = "For suspected pests or diseases, start with Integrated Pest Management (IPM): isolate affected foliage, monitor traps, improve field drainage/airflow, and avoid prophylactic spraying. Please consult your local Krishi Vigyan Kendra (KVK) or a qualified agronomist with clear photos before applying any chemical treatment or dosage.";
        } else if (q.contains("fertilizer") || q.contains("npk") || q.contains("urea") || q.contains("compost") || q.contains("organic")) {
            reply = "For balanced nutrition, base Nitrogen (N), Phosphorus (P), and Potassium (K) decisions on a recent soil health test. Combining organic inputs (compost, farmyard manure, vermicompost, green manure) with split nutrient application supports soil health and reduces runoff. Verify crop-specific schedules with your local KVK.";
        } else if (q.contains("transport") || q.contains("shipping") || q.contains("delivery")) {
            reply = "Interstate transport quotes are calculated transparently by LogisticsService before payment based on pickup state, delivery state, weight, and carrier option (e.g., Bharat RailKisan, KisanExpress, Deccan ColdChain).";
        } else if (q.contains("price") || q.contains("wholesale") || q.contains("moq") || q.contains("mandi")) {
            reply = "Wholesalers, Retailers, and Customers see role-specific prices configured directly by the farmer, including bulk discounts above the farmer's quantity threshold. Farmers always retain 100% final control over their selling price.";
        } else if (q.contains("payment") || q.contains("refund") || q.contains("upi")) {
            reply = "Payments support UPI, Cards, and Net Banking in sandbox mode via Razorpay Route / Cashfree Easy Split integration. Failed payments automatically release reserved stock.";
        } else if (q.contains("language")) {
            reply = "You can switch between India's 22 scheduled languages and English anytime from the top language selector or Profile Settings.";
        } else {
            reply = "Welcome to AgriMarket AI Support! Ask me about crop recommendations, pest/disease prevention, NPK/organic fertilizers, role-based wholesale/retail pricing, interstate transport quotes, order tracking, or language settings.";
        }
        return SupportChatResponse.builder()
                .reply(reply)
                .mode("AGRICULTURAL_DOMAIN_FALLBACK")
                .providerUsed("RULE_BASED")
                .advisoryDisclaimer(AGRI_ADVISORY_DISCLAIMER)
                .build();
    }

    private String normalizeLanguage(String preferredLanguage) {
        if (preferredLanguage == null || preferredLanguage.isBlank()) {
            return "en";
        }
        return preferredLanguage.trim().toLowerCase(Locale.ROOT);
    }
}
