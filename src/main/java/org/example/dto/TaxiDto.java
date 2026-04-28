package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.example.enums.TaxiType;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TaxiDto {

    @NotBlank(message = "Название такси не может быть пустым")
    String taxiName;

    @NotNull(message = "Тип такси должен быть выбран (ECONOMY, COMFORT, BUSINESS)")
    TaxiType taxiType;

    @NotBlank(message = "Лицензионный номер обязателен")
    String taxiLicensePlate;

    @PositiveOrZero(message = "Стаж не может быть отрицательным")
    float taxiExperience;
}