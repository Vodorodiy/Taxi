package org.example.repositories;

import org.example.models.CallTaxi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CallTaxiRepository extends JpaRepository<CallTaxi, Long> {
    @Query("SELECT ct FROM CallTaxi ct JOIN FETCH ct.taxi WHERE ct.userEmail = :email")
    List<CallTaxi> findAllByUserEmailWithTaxi(String email);
}
