package com.example.miobackend.service.impl;

import com.example.miobackend.service.StatsService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class StatsServiceImpl implements StatsService {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional(readOnly = true) // Aggiunto: Ottimizza le performance di lettura e gestione della memoria
    public Map<String, Object> getRoomsSummary() {
        // CORRETTO: Sostituito 'price_per_night' con 'max_price', coerentemente con l'entità Room.java
        String sql = "SELECT COUNT(*), AVG(max_price) FROM rooms";
        
        try {
            Object[] result = (Object[]) entityManager.createNativeQuery(sql).getSingleResult();
            
            // Gestione sicura dei risultati per evitare NullPointerException se la tabella è vuota
            Long totalRooms = result[0] != null ? ((Number) result[0]).longValue() : 0L;
            Double averagePrice = result[1] != null ? ((Number) result[1]).doubleValue() : 0.0;
            
            return Map.of(
                "total_rooms", totalRooms,
                "average_price", averagePrice,
                "description", "Statistiche aggregate generate tramite query nativa corretta"
            );
        } catch (Exception e) {
            throw new RuntimeException("Errore nel calcolo delle aggregazioni: " + e.getMessage());
        }
    }
}
