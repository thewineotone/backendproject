package com.example.miobackend.controller;

import com.example.miobackend.service.ExternalApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/external")
@CrossOrigin(origins = "*")
public class ExternalApiController {

    @Autowired
    private ExternalApiService externalApiService;

    @GetMapping("/weather")
    public ResponseEntity<Map<String, Object>> hotelWeather() {
        return ResponseEntity.ok(externalApiService.getWeatherForecast());
    }

    @GetMapping("/currency")
    public ResponseEntity<Map<String, Object>> currencyRates() {
        return ResponseEntity.ok(externalApiService.getExchangeRates());
    }
}
