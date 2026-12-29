package com.agrimarket.notification.service;

import com.agrimarket.common.enums.IndianLanguage;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class NotificationTemplateRegistryTest {

    private final NotificationTemplateRegistry registry = new NotificationTemplateRegistry();

    @Test
    void render_shouldSupportIndianScheduledLanguagesWithoutAiTranslation() {
        String telugu = registry.render("ORDER_CONFIRMED", "te", Map.of("order", "ORD-101", "amount", "20000"));
        String hindi = registry.render("ORDER_CONFIRMED", "hi", Map.of("order", "ORD-101", "amount", "20000"));
        String tamil = registry.render("ORDER_CONFIRMED", "ta", Map.of("order", "ORD-101", "amount", "20000"));

        assertTrue(telugu.contains("ORD-101") && telugu.contains("20000"));
        assertTrue(hindi.contains("ORD-101") && hindi.contains("ऑर्डर"));
        assertTrue(tamil.contains("ORD-101") && tamil.contains("ஆர்டர்"));
    }

    @Test
    void allTemplates_shouldCoverAll22ScheduledLanguagesPlusEnglishWithConsistentPlaceholders() {
        Map<String, Map<String, String>> samples = Map.of(
                "ORDER_CONFIRMED", Map.of("order", "ORD-77", "amount", "1500"),
                "PAYMENT_FAILED", Map.of("order", "ORD-88"),
                "SHIPMENT_UPDATE", Map.of("tracking", "TRK-99", "status", "IN_TRANSIT", "location", "Nagpur"),
                "LISTING_CORRECTION", Map.of("product", "Sona Masoori", "details", "Add cert number")
        );

        assertEquals(23, IndianLanguage.values().length);

        for (String key : List.of("ORDER_CONFIRMED", "PAYMENT_FAILED", "SHIPMENT_UPDATE", "LISTING_CORRECTION")) {
            Map<String, String> params = samples.get(key);
            String english = registry.render(key, "en", params);

            for (IndianLanguage lang : IndianLanguage.values()) {
                String code = lang.getCode();
                assertTrue(registry.hasTemplate(key, code), "Missing template " + key + " for language " + code);
                String rendered = registry.render(key, code, params);
                assertNotNull(rendered);
                assertFalse(rendered.isBlank(), "Blank template " + key + " for " + code);

                for (String value : params.values()) {
                    assertTrue(rendered.contains(value),
                            "Template " + key + " [" + code + "] missing substituted value: " + value);
                }
                for (String paramName : params.keySet()) {
                    assertFalse(rendered.contains("{" + paramName + "}"),
                            "Template " + key + " [" + code + "] left unreplaced placeholder: {" + paramName + "}");
                }
                if (!"en".equals(code)) {
                    assertNotEquals(english, rendered,
                            "Template " + key + " [" + code + "] must be translated, not copied from English");
                }
            }
        }
    }

    @Test
    void render_shouldFallbackToEnglishForUnsupportedLanguageCode() {
        String paramsOrder = "ORD-404";
        String expected = registry.render("PAYMENT_FAILED", "en", Map.of("order", paramsOrder));
        String actual = registry.render("PAYMENT_FAILED", "xx", Map.of("order", paramsOrder));
        assertEquals(expected, actual);
    }
}
