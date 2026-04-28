package org.example.dto;

import lombok.*;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CallTaxiResponse {
    String taxiName;
    BigDecimal finalPrice;
    String taxiType;
    String taxiLicensePlate;
    int time;
    int tripTime;
}
