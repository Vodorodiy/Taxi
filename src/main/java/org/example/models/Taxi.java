package org.example.models;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.example.enums.TaxiType;

import java.math.BigDecimal;

@Entity
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Taxi {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long taxiId;

    @Enumerated(EnumType.STRING)
    TaxiType taxiType;

    String taxiName;

    String taxiLicensePlate;

    float taxiExperience;

}
