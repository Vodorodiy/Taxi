package org.example.services;

import lombok.RequiredArgsConstructor;
import org.example.dto.*;
import org.example.models.CallTaxi;
import org.example.models.Taxi;
import org.example.repositories.CallTaxiRepository;
import org.example.repositories.TaxiRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CallTaxiService {

    private final TaxiRepository taxiRepository;
    private final TripCostService tripCostService;
    private final DistanceService distanceService;
    private final CallTaxiRepository callTaxiRepository;
    private final NotificationService notificationService;

    public CallTaxiResponse callTaxi(CallTaxiDto callTaxiDto, @AuthenticationPrincipal OAuth2User principal) {
        Taxi taxi = taxiRepository.findById(callTaxiDto.getTaxiId())
                .orElseThrow(() -> new RuntimeException("Taxi not found"));

        String userEmail = principal != null ? principal.getAttribute("email") : "Anonymous";
        if (userEmail == null) userEmail = principal.getAttribute("login"); // Если email приватный, берем ник

        double tripDistance = distanceService.calculateDistance(
                callTaxiDto.getLatFrom(), callTaxiDto.getLonFrom(),
                callTaxiDto.getLatTo(), callTaxiDto.getLonTo()
        );

        int timeToWait = (int) ((0.5 + Math.random() * 3.5) * 3);

        int tripTime = (int) (tripDistance * 2.4);

        BigDecimal finalPrice = tripCostService.calculateTripCost(
                taxi.getTaxiType(),
                tripDistance,
                tripTime
        );

        CallTaxi history = CallTaxi.builder()
                .taxiName(taxi.getTaxiName())
                .taxiType(taxi.getTaxiType().name())
                .price(finalPrice)
                .time(timeToWait)
                .tripTime(tripTime)
                .userEmail(userEmail)
                .build();

        callTaxiRepository.save(history);

        String message = String.format(
                "🚕 Заказ принят!\n" +
                        "Машина: %s (%s)\n" +
                        "Приедет через: %d мин.\n" +
                        "Время в пути: %d мин.\n" +
                        "Цена: %s руб.",
                taxi.getTaxiName(),
                taxi.getTaxiType(),
                timeToWait,
                tripTime,
                finalPrice
        );

        notificationService.sendTelegramMessage(message, callTaxiDto.getTelegramChatId());

        return CallTaxiResponse.builder()
                .taxiName(taxi.getTaxiName())
                .taxiType(taxi.getTaxiType().name())
                .taxiLicensePlate(taxi.getTaxiLicensePlate())
                .time(timeToWait)
                .tripTime(tripTime)
                .finalPrice(finalPrice)
                .build();
    }
}