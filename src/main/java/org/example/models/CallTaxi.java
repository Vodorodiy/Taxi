package org.example.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Entity
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CallTaxi {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    String taxiType;

    String taxiName;

    BigDecimal price;

    int time;

    int tripTime;

    String userEmail;
}
