package org.example.controllers;

import jakarta.validation.Valid; // Не забудь импорт
import lombok.RequiredArgsConstructor;
import org.example.dto.TaxiDto;
import org.example.models.Taxi;
import org.example.services.TaxiService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/taxi")
@RequiredArgsConstructor
public class TaxiController {

    private final TaxiService taxiService;

    @PostMapping("/save")
    public ResponseEntity<String> saveTaxi(@Valid @RequestBody TaxiDto taxiDto) {
        taxiService.saveTaxi(taxiDto);
        return new ResponseEntity<>("Регистрация прошла успешно", HttpStatus.CREATED);
    }

    @GetMapping("/all")
    public List<TaxiDto> getAllTaxis() {
        return taxiService.getAllTaxis();
    }

    @GetMapping("/{id}")
    public Taxi getTaxi(@PathVariable Long id) {
        return taxiService.getTaxiById(id);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteTaxi(@PathVariable Long id) {
        taxiService.deleteTaxi(id);
        return ResponseEntity.ok("Машина с id " + id + " успешно удалена");
    }
}
