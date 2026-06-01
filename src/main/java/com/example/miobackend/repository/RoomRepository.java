package com.example.miobackend.repository;

import com.example.miobackend.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    List<Room> findByAvailableTrue();

    // QUERY AVANZATA: Filtro dinamico multiplo + Ordinamento (Sorting) per prezzo crescente
    @Query("SELECT r FROM Room r WHERE (:roomType IS NULL OR r.roomType = :roomType) AND (:maxPrice IS NULL OR r.maxPrice <= :maxPrice) ORDER BY r.maxPrice ASC")
    List<Room> findByRoomTypeAndMaxPrice(@Param("roomType") String roomType, @Param("maxPrice") BigDecimal maxPrice);
}