package com.example.miobackend.controller;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/stats")
@CrossOrigin(origins = "*")
public class StatsController {

    @PersistenceContext
    private EntityManager entityManager;

    @GetMapping("/rooms-summary")
    public ResponseEntity<?> getRoomsSummary() {
        // AGGREGAZIONE: Conteggio totale e Prezzo Medio delle stanze
        String sql = "SELECT COUNT(*) as total, AVG(price_per_night) as average_price FROM rooms";
        
        try {
            Object[] result = (Object[]) entityManager.createNativeQuery(sql).getSingleResult();
            
            return ResponseEntity.ok(Map.of(
                "total_rooms", result[0],
                "average_price", result[1] != null ? result[1] : 0,
                "description", "Statistiche aggregate generate tramite query nativa"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Errore nel calcolo delle aggregazioni: " + e.getMessage());
        }
    }
}