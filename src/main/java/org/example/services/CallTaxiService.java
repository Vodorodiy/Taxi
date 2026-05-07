package org.example.services;

import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.*;
import org.example.exception.TaxiException;
import org.example.models.CallTaxi;
import org.example.models.Taxi;
import org.example.repositories.CallTaxiRepository;
import org.example.repositories.TaxiRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Slf4j
@Service
@RequiredArgsConstructor
public class CallTaxiService {

    private final TaxiRepository taxiRepository;
    private final TripCostService tripCostService;
    private final DistanceService distanceService;
    private final CallTaxiRepository callTaxiRepository;
    private final Executor taxiExecutor;
    private final KafkaTemplate<String, NotificationEvent> kafkaTemplate;

    private final MeterRegistry meterRegistry;

    @CacheEvict(value = "history", key = "#principal != null ? (#principal.getAttribute('email') ?: #principal.getAttribute('login')) : 'anonymous'")
    public CallTaxiResponse callTaxi(CallTaxiDto callTaxiDto, OAuth2User principal) {
        log.info("Начата обработка заказа. Пользователь: {}", getEmail(principal));

        CompletableFuture<Double> distanceFuture = CompletableFuture.supplyAsync(() ->
                distanceService.calculateDistance(
                        callTaxiDto.getLatFrom(), callTaxiDto.getLonFrom(),
                        callTaxiDto.getLatTo(), callTaxiDto.getLonTo()), taxiExecutor
        );

        CompletableFuture<Taxi> taxiFuture = CompletableFuture.supplyAsync(() ->
                taxiRepository.findById(callTaxiDto.getTaxiId())
                        .orElseThrow(() -> new TaxiException("Такси не найдено")), taxiExecutor
        );

        CompletableFuture<BigDecimal> priceFuture = distanceFuture.thenCombineAsync(taxiFuture,
                (distance, taxi) -> {
                    int estimatedTime = (int) (distance * 2.4);
                    return tripCostService.calculateTripCost(taxi.getTaxiType(), distance, estimatedTime);
                }, taxiExecutor
        );

        try {
            double tripDistance = distanceFuture.get();
            Taxi taxi = taxiFuture.get();
            BigDecimal finalPrice = priceFuture.get();

            int tripTime = (int) (tripDistance * 2.4);
            int timeToWait = (int) ((0.5 + Math.random() * 3.5) * 3);

            CallTaxi history = CallTaxi.builder()
                    .taxi(taxi)
                    .price(finalPrice)
                    .time(timeToWait)
                    .tripTime(tripTime)
                    .userEmail(getEmail(principal))
                    .build();

            callTaxiRepository.save(history);

            meterRegistry.counter("taxi_orders_total", "type", taxi.getTaxiType().name()).increment();
            meterRegistry.summary("taxi_revenue_total").record(finalPrice.doubleValue());

            String message = String.format("🚕 Заказ принят! Машина: %s, Цена: %s", taxi.getTaxiName(), finalPrice);
            kafkaTemplate.send("taxi-notifications", new NotificationEvent(message, callTaxiDto.getTelegramChatId()));

            return CallTaxiResponse.builder()
                    .taxiName(taxi.getTaxiName())
                    .taxiType(taxi.getTaxiType().name())
                    .taxiLicensePlate(taxi.getTaxiLicensePlate())
                    .time(timeToWait)
                    .tripTime(tripTime)
                    .finalPrice(finalPrice)
                    .build();

        } catch (Exception e) {
            meterRegistry.counter("taxi_orders_errors_total").increment();
            Throwable cause = (e.getCause() != null) ? e.getCause() : e;
            log.error("Ошибка заказа: {}", cause.getMessage());
            throw new TaxiException("Ошибка: " + cause.getMessage());
        }
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "history", key = "#principal != null ? (#principal.getAttribute('email') ?: #principal.getAttribute('login')) : 'anonymous'")
    public List<CallTaxiResponse> getUserHistory(OAuth2User principal) {
        String email = getEmail(principal);
        return callTaxiRepository.findAllByUserEmailWithTaxi(email).stream()
                .map(ct -> CallTaxiResponse.builder()
                        .taxiName(ct.getTaxi().getTaxiName())
                        .finalPrice(ct.getPrice())
                        .taxiType(ct.getTaxi().getTaxiType().name())
                        .taxiLicensePlate(ct.getTaxi().getTaxiLicensePlate())
                        .time(ct.getTime())
                        .tripTime(ct.getTripTime())
                        .build())
                .toList();
    }

    private String getEmail(OAuth2User principal) {
        if (principal == null) return "anonymous";
        String email = principal.getAttribute("email");
        if (email != null) return email;
        String login = principal.getAttribute("login");
        return login != null ? login : "anonymous";
    }
}
