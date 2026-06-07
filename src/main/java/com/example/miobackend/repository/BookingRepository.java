package com.example.miobackend.repository;

import com.example.miobackend.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository 
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // ==========================================
    // CRITICO: METODO AGGIUNTO PER SBLOCCARE IL SERVICE
    // ==========================================
    /**
     * Query derivata automatica per estrarre la cronologia completa delle prenotazioni di un utente.
     * Spring Data JPA la traduce autonomamente in: SELECT * FROM booking WHERE user_id = ?
     */
    List<Booking> findByUserId(Long userId);

    // ==========================================
    // QUERY DERIVATE (Correzioni Good Practices del Collega)
    // ==========================================
    
    // 1. Sostituita la vecchia @Query manuale con una query derivata nativa per intervallo di date
    List<Booking> findByCheckInGreaterThanEqualAndCheckOutLessThanEqual(LocalDateTime start, LocalDateTime end);

    // 2. Risposta alla critica del collega: rimosso il decoratore @Query superfluo. 
    // Grazie alle convenzioni di naming, JPA genera da solo il COUNT basandosi sulla relazione "room.id"
    long countByRoomId(Long roomId);

    // ==========================================
    // AGGIUNTE REQUISITI HANDOVER (Query Complesse e Aggregazioni)
    // ==========================================

    // 3. Filtri avanzati con condizioni multiple (Stanza + Date)
    @Query("SELECT b FROM Booking b WHERE b.room.roomType = :roomType " +
           "AND b.checkIn >= :startDate AND b.checkOut <= :endDate")
    List<Booking> findBookingsByFilter(
            @Param("roomType") String roomType,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    // 4. Condizione multipla + Ordinamento decrescente (Sorting)
    @Query("SELECT b FROM Booking b WHERE b.guest.id = :guestId AND b.totalPrice > :minPrice ORDER BY b.totalPrice DESC")
    List<Booking> findExpensiveBookingsByGuest(
            @Param("guestId") Long guestId,
            @Param("minPrice") BigDecimal minPrice
    );

    // 5. Aggregazione monetaria (SUM) per calcolare i ricavi complessivi di una stanza
    @Query("SELECT SUM(b.totalPrice) FROM Booking b WHERE b.room.id = :roomId")
    BigDecimal calculateTotalRevenueByRoom(@Param("roomId") Long roomId);

    // 6. Aggregazione statistica (AVG) per calcolare la spesa media delle prenotazioni gestite da un utente/staff
    @Query("SELECT AVG(b.totalPrice) FROM Booking b WHERE b.user.id = :userId")
    BigDecimal calculateAverageBookingPriceByUser(@Param("userId") Long userId);
}