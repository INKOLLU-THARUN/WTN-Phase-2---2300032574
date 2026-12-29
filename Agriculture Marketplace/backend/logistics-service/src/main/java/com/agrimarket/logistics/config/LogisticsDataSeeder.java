package com.agrimarket.logistics.config;

import com.agrimarket.logistics.entity.TransportProvider;
import com.agrimarket.logistics.repository.TransportProviderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class LogisticsDataSeeder implements CommandLineRunner {

    private final TransportProviderRepository providerRepository;

    @Override
    public void run(String... args) {
        if (providerRepository.count() > 0) return;

        providerRepository.saveAll(List.of(
                TransportProvider.builder()
                        .providerCode("KISAN-EXPRESS")
                        .providerName("KisanExpress Agro Freight")
                        .vehicleType("10-Ton Covered Agri Truck")
                        .baseChargeInr(BigDecimal.valueOf(350))
                        .ratePerKmInr(BigDecimal.valueOf(1.20))
                        .ratePerKgInr(BigDecimal.valueOf(0.85))
                        .coldChainSupported(false)
                        .averageSpeedKmPerDay(420)
                        .active(true)
                        .rateSourceNote("Configured carrier tariff card (Simulated)")
                        .build(),
                TransportProvider.builder()
                        .providerCode("BHARAT-RAIL")
                        .providerName("Bharat RailKisan Parcel")
                        .vehicleType("Dedicated Agri Rail Wagon")
                        .baseChargeInr(BigDecimal.valueOf(250))
                        .ratePerKmInr(BigDecimal.valueOf(0.75))
                        .ratePerKgInr(BigDecimal.valueOf(0.65))
                        .coldChainSupported(false)
                        .averageSpeedKmPerDay(550)
                        .active(true)
                        .rateSourceNote("Configured rail parcel tariff card (Simulated)")
                        .build(),
                TransportProvider.builder()
                        .providerCode("DECCAN-REEFER")
                        .providerName("Deccan ColdChain Logistics")
                        .vehicleType("Temperature-Controlled Reefer Van")
                        .baseChargeInr(BigDecimal.valueOf(600))
                        .ratePerKmInr(BigDecimal.valueOf(1.85))
                        .ratePerKgInr(BigDecimal.valueOf(1.40))
                        .coldChainSupported(true)
                        .averageSpeedKmPerDay(480)
                        .active(true)
                        .rateSourceNote("Configured cold-chain partner tariff card (Simulated)")
                        .build(),
                TransportProvider.builder()
                        .providerCode("GRAMIN-MINI")
                        .providerName("Gramin Direct Mini-Carrier")
                        .vehicleType("2-Ton Tata Ace / Pickup")
                        .baseChargeInr(BigDecimal.valueOf(220))
                        .ratePerKmInr(BigDecimal.valueOf(1.40))
                        .ratePerKgInr(BigDecimal.valueOf(1.10))
                        .coldChainSupported(false)
                        .averageSpeedKmPerDay(380)
                        .active(true)
                        .rateSourceNote("Configured regional carrier tariff card (Simulated)")
                        .build()
        ));
    }
}
