package org.example.repositories;

import org.example.models.CallTaxi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CallTaxiRepository extends JpaRepository<CallTaxi, Long> {
}
