package org.example.services;

import org.example.enums.TaxiType;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class TripCostService {

    public BigDecimal calculateTripCost(TaxiType type, double distance, int tripTimeMinutes) {

        BigDecimal baseClick;
        BigDecimal pricePerKm;
        BigDecimal pricePerMin;

        switch (type) {
            case BUSINESS -> {
                baseClick = new BigDecimal("400");
                pricePerKm = new BigDecimal("40");
                pricePerMin = new BigDecimal("20");
            }
            case COMFORT -> {
                baseClick = new BigDecimal("200");
                pricePerKm = new BigDecimal("30");
                pricePerMin = new BigDecimal("15");
            }
            default -> { // ECONOMY
                baseClick = new BigDecimal("100");
                pricePerKm = new BigDecimal("20");
                pricePerMin = new BigDecimal("10");
            }
        }


        BigDecimal distanceCost = pricePerKm.multiply(BigDecimal.valueOf(distance));
        BigDecimal timeCost = pricePerMin.multiply(BigDecimal.valueOf(tripTimeMinutes));

        BigDecimal total = baseClick.add(distanceCost).add(timeCost);

        return total.setScale(0, RoundingMode.DOWN);
    }
}
