package com.agrimarket.logistics.service;

import com.agrimarket.logistics.dto.LogisticsDtos.QuoteRequest;
import com.agrimarket.logistics.entity.TransportProvider;
import com.agrimarket.logistics.entity.TransportQuotation;
import com.agrimarket.logistics.repository.ShipmentBookingRepository;
import com.agrimarket.logistics.repository.TransportProviderRepository;
import com.agrimarket.logistics.repository.TransportQuotationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LogisticsServiceTest {

    @Mock private TransportProviderRepository providerRepository;
    @Mock private TransportQuotationRepository quotationRepository;
    @Mock private ShipmentBookingRepository shipmentRepository;
    @Mock private KafkaTemplate<String, Object> kafkaTemplate;

    private LogisticsService logisticsService;

    @BeforeEach
    void setUp() {
        logisticsService = new LogisticsService(providerRepository, quotationRepository, shipmentRepository, kafkaTemplate);
    }

    @Test
    void calculateQuotations_shouldCompareInterstateRatesInAscendingOrder() {
        TransportProvider rail = TransportProvider.builder()
                .providerCode("BHARAT-RAIL").providerName("Bharat RailKisan").vehicleType("Rail Wagon")
                .baseChargeInr(BigDecimal.valueOf(250)).ratePerKmInr(BigDecimal.valueOf(0.75))
                .ratePerKgInr(BigDecimal.valueOf(0.65)).coldChainSupported(false).averageSpeedKmPerDay(550).active(true).build();
        TransportProvider truck = TransportProvider.builder()
                .providerCode("KISAN-EXPRESS").providerName("KisanExpress").vehicleType("10-Ton Truck")
                .baseChargeInr(BigDecimal.valueOf(350)).ratePerKmInr(BigDecimal.valueOf(1.20))
                .ratePerKgInr(BigDecimal.valueOf(0.85)).coldChainSupported(false).averageSpeedKmPerDay(420).active(true).build();

        when(providerRepository.findByActiveTrue()).thenReturn(List.of(truck, rail));
        when(quotationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        List<TransportQuotation> quotes = logisticsService.calculateQuotations(QuoteRequest.builder()
                .pickupState("Andhra Pradesh")
                .deliveryState("Maharashtra")
                .weightKg(BigDecimal.valueOf(500))
                .coldChainRequired(false)
                .build());

        assertEquals(2, quotes.size());
        assertEquals("BHARAT-RAIL", quotes.get(0).getProviderCode());
        assertTrue(quotes.get(0).getQuotedChargeInr().compareTo(quotes.get(1).getQuotedChargeInr()) <= 0);
        assertTrue(quotes.get(0).getDistanceKm() > 500);
    }
}
