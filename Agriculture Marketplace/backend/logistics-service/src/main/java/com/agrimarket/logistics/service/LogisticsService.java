package com.agrimarket.logistics.service;

import com.agrimarket.common.events.KafkaTopics;
import com.agrimarket.common.events.MarketplaceEvents.LogisticsEvent;
import com.agrimarket.common.exception.BusinessException;
import com.agrimarket.common.exception.ResourceNotFoundException;
import com.agrimarket.logistics.dto.LogisticsDtos.*;
import com.agrimarket.logistics.entity.DeliveryTrackingEvent;
import com.agrimarket.logistics.entity.ShipmentBooking;
import com.agrimarket.logistics.entity.TransportProvider;
import com.agrimarket.logistics.entity.TransportQuotation;
import com.agrimarket.logistics.repository.ShipmentBookingRepository;
import com.agrimarket.logistics.repository.TransportProviderRepository;
import com.agrimarket.logistics.repository.TransportQuotationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class LogisticsService {

    private final TransportProviderRepository providerRepository;
    private final TransportQuotationRepository quotationRepository;
    private final ShipmentBookingRepository shipmentRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    // Approximate state capital coordinates (lat, lon) for deterministic Indian interstate distance calculation
    private static final Map<String, double[]> INDIAN_STATE_COORDS = Map.ofEntries(
            Map.entry("andhra pradesh", new double[]{16.51, 80.65}),
            Map.entry("arunachal pradesh", new double[]{27.08, 93.61}),
            Map.entry("assam", new double[]{26.14, 91.74}),
            Map.entry("bihar", new double[]{25.60, 85.14}),
            Map.entry("chhattisgarh", new double[]{21.25, 81.63}),
            Map.entry("delhi", new double[]{28.61, 77.21}),
            Map.entry("goa", new double[]{15.49, 73.83}),
            Map.entry("gujarat", new double[]{23.22, 72.64}),
            Map.entry("haryana", new double[]{30.73, 76.78}),
            Map.entry("himachal pradesh", new double[]{31.10, 77.17}),
            Map.entry("jharkhand", new double[]{23.34, 85.31}),
            Map.entry("karnataka", new double[]{12.97, 77.59}),
            Map.entry("kerala", new double[]{8.52, 76.94}),
            Map.entry("madhya pradesh", new double[]{23.26, 77.41}),
            Map.entry("maharashtra", new double[]{19.08, 72.88}),
            Map.entry("manipur", new double[]{24.82, 93.94}),
            Map.entry("meghalaya", new double[]{25.58, 91.89}),
            Map.entry("odisha", new double[]{20.30, 85.82}),
            Map.entry("punjab", new double[]{30.90, 75.86}),
            Map.entry("rajasthan", new double[]{26.91, 75.79}),
            Map.entry("tamil nadu", new double[]{13.08, 80.27}),
            Map.entry("telangana", new double[]{17.39, 78.49}),
            Map.entry("uttar pradesh", new double[]{26.85, 80.95}),
            Map.entry("uttarakhand", new double[]{30.32, 78.03}),
            Map.entry("west bengal", new double[]{22.57, 88.36})
    );

    public List<TransportProvider> getActiveProviders() {
        return providerRepository.findByActiveTrue();
    }

    @Transactional
    public List<TransportQuotation> calculateQuotations(QuoteRequest req) {
        int distanceKm = estimateInterstateDistanceKm(req.getPickupState(), req.getDeliveryState());
        List<TransportProvider> providers = providerRepository.findByActiveTrue();

        List<TransportQuotation> quotes = new ArrayList<>();
        for (TransportProvider p : providers) {
            if (req.isColdChainRequired() && !p.isColdChainSupported()) {
                continue;
            }
            BigDecimal distanceCost = p.getRatePerKmInr().multiply(BigDecimal.valueOf(distanceKm));
            BigDecimal weightCost = p.getRatePerKgInr().multiply(req.getWeightKg());
            BigDecimal total = p.getBaseChargeInr().add(distanceCost).add(weightCost)
                    .setScale(2, RoundingMode.HALF_UP);

            int days = Math.max(1, (int) Math.ceil((double) distanceKm / Math.max(1, p.getAverageSpeedKmPerDay())) + 1);
            String quoteCode = "QT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

            TransportQuotation saved = quotationRepository.save(TransportQuotation.builder()
                    .quoteCode(quoteCode)
                    .providerCode(p.getProviderCode())
                    .providerName(p.getProviderName())
                    .vehicleType(p.getVehicleType())
                    .pickupState(req.getPickupState())
                    .deliveryState(req.getDeliveryState())
                    .distanceKm(distanceKm)
                    .weightKg(req.getWeightKg())
                    .quotedChargeInr(total)
                    .estimatedDays(days)
                    .quotationLabel("Configured Partner Rate Card (Simulated Quotation)")
                    .build());
            quotes.add(saved);
        }
        quotes.sort(Comparator.comparing(TransportQuotation::getQuotedChargeInr));
        return quotes;
    }

    @Transactional
    public ShipmentBooking bookShipment(BookShipmentRequest req) {
        Optional<ShipmentBooking> existing = shipmentRepository.findByOrderId(req.getOrderId());
        if (existing.isPresent()) {
            return existing.get();
        }
        TransportProvider provider = providerRepository.findByProviderCode(req.getProviderCode())
                .orElseThrow(() -> new ResourceNotFoundException("Transport provider not found: " + req.getProviderCode()));

        int distanceKm = estimateInterstateDistanceKm(req.getPickupState(), req.getDeliveryState());
        BigDecimal totalCharge = provider.getBaseChargeInr()
                .add(provider.getRatePerKmInr().multiply(BigDecimal.valueOf(distanceKm)))
                .add(provider.getRatePerKgInr().multiply(req.getWeightKg()))
                .setScale(2, RoundingMode.HALF_UP);
        int days = Math.max(1, (int) Math.ceil((double) distanceKm / Math.max(1, provider.getAverageSpeedKmPerDay())) + 1);

        String trackingNumber = "AGRI-TRK-" + (100000 + Math.abs(req.getOrderId().hashCode() % 900000)) + "-" + req.getOrderId();

        ShipmentBooking booking = ShipmentBooking.builder()
                .orderId(req.getOrderId())
                .trackingNumber(trackingNumber)
                .providerCode(provider.getProviderCode())
                .providerName(provider.getProviderName())
                .pickupState(req.getPickupState())
                .pickupCity(req.getPickupCity())
                .deliveryState(req.getDeliveryState())
                .deliveryCity(req.getDeliveryCity())
                .weightKg(req.getWeightKg())
                .transportChargeInr(totalCharge)
                .status("BOOKED")
                .estimatedDeliveryDate(LocalDate.now().plusDays(days))
                .build();

        booking.getTrackingHistory().add(DeliveryTrackingEvent.builder()
                .shipment(booking)
                .status("BOOKED")
                .location(req.getPickupCity() + ", " + req.getPickupState())
                .remarks("Pickup scheduled with " + provider.getProviderName() + " (" + provider.getVehicleType() + ")")
                .eventTime(Instant.now())
                .build());

        booking = shipmentRepository.save(booking);
        publishLogisticsEvent(KafkaTopics.SHIPMENT_BOOKED, booking, req.getPickupCity() + ", " + req.getPickupState(), "Shipment booked");
        return booking;
    }

    @Transactional
    public ShipmentBooking updateDeliveryStatus(Long orderId, TrackingUpdateRequest req) {
        ShipmentBooking booking = shipmentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found for order: " + orderId));
        if ("CANCELLED".equals(booking.getStatus()) || "DELIVERED".equals(booking.getStatus())) {
            throw new BusinessException("Cannot update shipment in terminal status: " + booking.getStatus());
        }
        booking.setStatus(req.getStatus());
        booking.getTrackingHistory().add(DeliveryTrackingEvent.builder()
                .shipment(booking)
                .status(req.getStatus())
                .location(req.getLocation())
                .remarks(req.getRemarks())
                .eventTime(Instant.now())
                .build());
        booking = shipmentRepository.save(booking);
        publishLogisticsEvent(KafkaTopics.DELIVERY_STATUS_UPDATED, booking, req.getLocation(), req.getRemarks());
        return booking;
    }

    @Transactional
    public ShipmentBooking cancelShipment(Long orderId, String reason) {
        ShipmentBooking booking = shipmentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found for order: " + orderId));
        if ("DELIVERED".equals(booking.getStatus()) || "CANCELLED".equals(booking.getStatus())) {
            throw new BusinessException("Cannot cancel shipment in terminal status: " + booking.getStatus(),
                    org.springframework.http.HttpStatus.CONFLICT, "INVALID_SHIPMENT_STATE");
        }
        booking.setStatus("CANCELLED");
        booking.getTrackingHistory().add(DeliveryTrackingEvent.builder()
                .shipment(booking)
                .status("CANCELLED")
                .location(booking.getPickupCity() + ", " + booking.getPickupState())
                .remarks("Transport cancelled: " + reason)
                .eventTime(Instant.now())
                .build());
        booking = shipmentRepository.save(booking);
        publishLogisticsEvent(KafkaTopics.DELIVERY_STATUS_UPDATED, booking, booking.getPickupCity(), "Cancelled: " + reason);
        return booking;
    }

    public ShipmentBooking trackByOrderId(Long orderId) {
        return shipmentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found for order: " + orderId));
    }

    public ShipmentBooking trackByNumber(String trackingNumber) {
        return shipmentRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Tracking number not found: " + trackingNumber));
    }

    public List<ShipmentBooking> getAllShipments() {
        return shipmentRepository.findAll();
    }

    public int estimateInterstateDistanceKm(String pickupState, String deliveryState) {
        if (pickupState == null || deliveryState == null) return 450;
        String pKey = pickupState.trim().toLowerCase();
        String dKey = deliveryState.trim().toLowerCase();
        if (pKey.equals(dKey)) return 140; // Intra-state average haul

        double[] c1 = INDIAN_STATE_COORDS.getOrDefault(pKey, new double[]{21.15, 79.09});
        double[] c2 = INDIAN_STATE_COORDS.getOrDefault(dKey, new double[]{22.57, 78.96});
        double r = 6371.0;
        double dLat = Math.toRadians(c2[0] - c1[0]);
        double dLon = Math.toRadians(c2[1] - c1[1]);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(c1[0])) * Math.cos(Math.toRadians(c2[0]))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double straightKm = 2 * r * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return Math.max(150, (int) Math.round(straightKm * 1.22)); // Road tortuosity factor
    }

    private void publishLogisticsEvent(String topic, ShipmentBooking booking, String location, String remarks) {
        try {
            kafkaTemplate.send(topic, String.valueOf(booking.getOrderId()), LogisticsEvent.builder()
                    .shipmentId(booking.getId())
                    .orderId(booking.getOrderId())
                    .trackingNumber(booking.getTrackingNumber())
                    .providerCode(booking.getProviderCode())
                    .providerName(booking.getProviderName())
                    .status(booking.getStatus())
                    .currentLocation(location)
                    .remarks(remarks)
                    .build());
        } catch (Exception ex) {
            log.warn("Failed to publish {} for order {}: {}", topic, booking.getOrderId(), ex.getMessage());
        }
    }
}
