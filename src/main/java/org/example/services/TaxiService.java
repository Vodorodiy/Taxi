package org.example.services;

import lombok.RequiredArgsConstructor;
import org.example.dto.TaxiDto;
import org.example.models.Taxi;
import org.example.repositories.TaxiRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaxiService {

    private final TaxiRepository taxiRepository;

    public  void saveTaxi(TaxiDto taxiDto) {
        Taxi taxi = Taxi.builder()
                .taxiName(taxiDto.getTaxiName())
                .taxiType(taxiDto.getTaxiType())
                .taxiLicensePlate(taxiDto.getTaxiLicensePlate())
                .taxiExperience(taxiDto.getTaxiExperience())
                .build();
        taxiRepository.save(taxi);
    }

    public List<Taxi> getAllTaxis() {
        return taxiRepository.findAll();
    }

    public void deleteTaxi(Long id) {
        taxiRepository.deleteById(id);
    }
}
