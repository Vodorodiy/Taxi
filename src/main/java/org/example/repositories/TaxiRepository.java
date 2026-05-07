package org.example.repositories;

import org.example.models.Taxi;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaxiRepository extends JpaRepository<Taxi, Long> {

    boolean existsByTaxiLicensePlate(String licensePlate);
}
