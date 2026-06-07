package com.example.miobackend.service.impl;

import com.example.miobackend.service.ExternalApiService;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Service
public class ExternalApiServiceImpl implements ExternalApiService {

    private final RestTemplate restTemplate;


    public ExternalApiServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

// SECURITY NOTE: These services (Open-Meteo and ExchangeRate-API) are public and free endpoints.
// Since they do not require any API Key or authentication, the URLs can remain exposed without security risks.

    @Override
    public Map<String, Object> getWeatherForecast() {
        String url = "https://api.open-meteo.com/v1/forecast?latitude=41.8902&longitude=12.4922&current_weather=true";
        try {
            return restTemplate.getForObject(url, Map.class);
        } catch (Exception e) {
            return Map.of("error", "Impossibile recuperare il meteo", "details", e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getExchangeRates() {
        String url = "https://open.er-api.com/v6/latest/EUR";
        try {
            return restTemplate.getForObject(url, Map.class);
        } catch (Exception e) {
            return Map.of("error", "Impossibile recuperare i tassi di cambio", "details", e.getMessage());
        }
    }
}