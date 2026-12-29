package com.agrimarket.ai.service;

import com.agrimarket.ai.dto.AiDtos.*;
import com.agrimarket.ai.repository.AIListingReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiAgentServiceTest {

    @Mock private AIListingReviewRepository reviewRepository;
    @Mock private KafkaTemplate<String, Object> kafkaTemplate;
    @Mock private LlmClient llmClient;

    private AiAgentService aiAgentService;

    @BeforeEach
    void setUp() {
        aiAgentService = new AiAgentService(reviewRepository, kafkaTemplate, llmClient);
    }

    @Test
    void suggestListingDetails_shouldRequireFarmerConfirmation() {
        ListingAssistResponse res = aiAgentService.suggestListingDetails(ListingAssistRequest.builder()
                .imageFilename("organic_sona_rice.jpg")
                .farmerNotes("Fresh harvest from Godavari")
                .state("Andhra Pradesh")
                .build());

        assertTrue(res.getSuggestedName().contains("Rice"));
        assertTrue(res.getSafetyDisclaimer().contains("Farmer must manually confirm"));
    }

    @Test
    void suggestListingDetails_preservesFarmerNotesWhenNoKeywordMatches() {
        when(llmClient.isConfigured()).thenReturn(false);

        ListingAssistResponse res = aiAgentService.suggestListingDetails(ListingAssistRequest.builder()
                .imageFilename("IMG_20261227_123456.jpg")
                .farmerNotes("Organic Groundnut")
                .state("Andhra Pradesh")
                .build());

        assertEquals("Organic Groundnut", res.getSuggestedName());
        assertNotEquals("Fresh Farm Agricultural Produce", res.getSuggestedName());
    }

    @Test
    void validateListing_shouldFlagMissingOrganicCertAndShortDescription() {
        ListingValidationResponse res = aiAgentService.validateListing(ListingValidationRequest.builder()
                .productId(1L).farmerId(2L).name("Rice").description("Good").unit("kg")
                .price(BigDecimal.valueOf(40)).quantity(BigDecimal.valueOf(500)).organicClaimed(true).build());

        assertTrue(res.isRequiresAdminReview());
        assertEquals(2, res.getIssues().size());
    }

    @Test
    void customerSupport_usesLlmProviderAndPropagatesLanguage() {
        when(llmClient.isConfigured()).thenReturn(true);
        when(llmClient.getModel()).thenReturn("gpt-4o-mini");
        when(llmClient.generateCompletion(contains("'te'"), eq("What crop suits Kharif?")))
                .thenReturn(Optional.of("ఖరీఫ్ సీజన్లో వరి, పత్తి మంచి పంటలు."));

        SupportChatResponse res = aiAgentService.customerSupport(SupportChatRequest.builder()
                .query("What crop suits Kharif?")
                .userRole("FARMER")
                .preferredLanguage("te")
                .build());

        assertEquals("LLM_PROVIDER", res.getMode());
        assertEquals("gpt-4o-mini", res.getProviderUsed());
        assertNotNull(res.getAdvisoryDisclaimer());
    }

    @Test
    void customerSupport_fallsBackToAgriculturalDomainRulesForCropPestAndFertilizer() {
        when(llmClient.isConfigured()).thenReturn(false);

        SupportChatResponse crop = aiAgentService.customerSupport(SupportChatRequest.builder().query("crop season advice").build());
        assertEquals("AGRICULTURAL_DOMAIN_FALLBACK", crop.getMode());
        assertTrue(crop.getReply().contains("Kharif"));

        SupportChatResponse pest = aiAgentService.customerSupport(SupportChatRequest.builder().query("pest blight on leaves").build());
        assertEquals("AGRICULTURAL_DOMAIN_FALLBACK", pest.getMode());
        assertTrue(pest.getReply().contains("KVK"));

        SupportChatResponse fertilizer = aiAgentService.customerSupport(SupportChatRequest.builder().query("organic fertilizer NPK").build());
        assertEquals("AGRICULTURAL_DOMAIN_FALLBACK", fertilizer.getMode());
        assertTrue(fertilizer.getReply().contains("soil health test"));
    }
}
