package org.example.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.example.enums.TaxiType;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Taxi implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long taxiId;

    @Enumerated(EnumType.STRING)
    TaxiType taxiType;

    String taxiName;

    String taxiLicensePlate;

    float taxiExperience;

    @JsonIgnore
    @OneToMany(mappedBy = "taxi", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude
    List<CallTaxi> calls;
}
