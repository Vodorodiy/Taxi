package org.example.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CallTaxiDto {

    @NotNull(message = "ID такси обязателен")
    Long taxiId;

    @Min(value = -90, message = "Широта не может быть меньше -90")
    @Max(value = 90, message = "Широта не может быть больше 90")
    double latFrom;

    @Min(value = -90, message = "Широта не может быть меньше -90")
    @Max(value = 90, message = "Широта не может быть больше 90")
    double latTo;

    @Min(value = -180, message = "Долгота не может быть меньше -180")
    @Max(value = 180, message = "Долгота не может быть больше 180")
    double lonFrom;

    @Min(value = -180, message = "Долгота не может быть меньше -180")
    @Max(value = 180, message = "Долгота не может быть больше 180")
    double lonTo;

    @NotBlank(message = "Telegram Chat ID обязателен для получения уведомлений")
    String telegramChatId;
}
