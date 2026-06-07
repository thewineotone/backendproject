package com.example.miobackend.service;

import java.util.Map;

public interface ExternalApiService {
    Map<String, Object> getWeatherForecast();
    Map<String, Object> getExchangeRates();
}