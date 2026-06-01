package com.example.miobackend.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Service
public class ExternalApiService {

    private final RestTemplate restTemplate = new RestTemplate();

    // 1° API ESTERNA: Open-Meteo (Previsioni per l'hotel, es. coordinate generiche di Roma)
    public Map<String, Object> getWeatherForecast() {
        String url = "https://api.open-meteo.com/v1/forecast?latitude=41.8902&longitude=12.4922&current_weather=true";
        try {
            return restTemplate.getForObject(url, Map.class);
        } catch (Exception e) {
            return Map.of("error", "Impossibile recuperare il meteo", "details", e.getMessage());
        }
    }

    // 2° API ESTERNA: ExchangeRate-API (Conversione tassi di cambio EUR -> USD/GBP)
    public Map<String, Object> getExchangeRates() {
        String url = "https://open.er-api.com/v6/latest/EUR";
        try {
            return restTemplate.getForObject(url, Map.class);
        } catch (Exception e) {
            return Map.of("error", "Impossibile recuperare i tassi di cambio", "details", e.getMessage());
        }
    }
}