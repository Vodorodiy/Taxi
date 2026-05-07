package org.example.services;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.dto.TaxiDto;
import org.example.exception.TaxiException;
import org.example.models.Taxi;
import org.example.repositories.TaxiRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaxiService {

    private final TaxiRepository taxiRepository;

    @Transactional
    public void saveTaxi(TaxiDto taxiDto) {
        if (taxiRepository.existsByTaxiLicensePlate(taxiDto.getTaxiLicensePlate())) {
            throw new TaxiException("Такси с таким номером уже зарегистрировано");
        }

        Taxi taxi = Taxi.builder()
                .taxiName(taxiDto.getTaxiName())
                .taxiType(taxiDto.getTaxiType())
                .taxiLicensePlate(taxiDto.getTaxiLicensePlate())
                .taxiExperience(taxiDto.getTaxiExperience())
                .build();

        taxiRepository.save(taxi);
    }
        public List<TaxiDto> getAllTaxis() {
            return taxiRepository.findAll().stream()
                    .map(taxi -> TaxiDto.builder()
                            .taxiId(taxi.getTaxiId())
                            .taxiName(taxi.getTaxiName())
                            .taxiType(taxi.getTaxiType())
                            .taxiLicensePlate(taxi.getTaxiLicensePlate())
                            .taxiExperience(taxi.getTaxiExperience())
                            .build())
                    .toList();
        }

    public void deleteTaxi(Long id) {
        taxiRepository.deleteById(id);
    }

    public Taxi getTaxiById(Long id) {
        return taxiRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Такси не найдено"));
    }
}
