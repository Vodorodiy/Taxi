package org.example.dto;

import jakarta.validation.constraints.*;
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

    Long taxiId;

    @NotBlank(message = "Название такси не может быть пустым")
    String taxiName;

    @NotNull(message = "Тип такси должен быть выбран (ECONOMY, COMFORT, BUSINESS)")
    TaxiType taxiType;

    @NotBlank(message = "Лицензионный номер обязателен")
    @Pattern(regexp = "^[A-Z0-9-]{5,15}$", message = "Некорректный формат номера")
    String taxiLicensePlate;

    @PositiveOrZero(message = "Стаж не может быть отрицательным")
    float taxiExperience;
}