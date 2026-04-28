package org.example.controllers;

import org.example.dto.TaxiDto;
import org.example.models.Taxi;
import org.example.services.TaxiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class TaxiController {
    @Autowired
    TaxiService taxiService;

    @PostMapping("/taxi/save")
    public String saveTaxi(@RequestBody TaxiDto taxiDto) { taxiService.saveTaxi(taxiDto); return "Регистрация прошла успешно"; }

    @GetMapping("/taxi/all")
    public List<Taxi> getAllTaxis() {
        return taxiService.getAllTaxis();
    }

    @DeleteMapping("/taxi/delete/{id}")
    public String deleteTaxi(@PathVariable Long id) {
        taxiService.deleteTaxi(id);
        return "Машина с id " + id + " успешно удалена";
    }
}
