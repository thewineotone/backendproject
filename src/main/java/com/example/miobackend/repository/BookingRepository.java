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

    // 1. Il tuo metodo originale per il periodo
    @Query("SELECT b FROM Booking b WHERE b.checkIn >= :start AND b.checkOut <= :end")
    List<Booking> findBookingsInPeriod(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    // 2. Il tuo metodo originale di conteggio (Aggregazione COUNT)
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.room.id = :roomId")
    long countBookingsByRoomId(@Param("roomId") Long roomId);

    // 3. AGGIUNTA HANDOVER: Filtri avanzati con condizioni multiple (Stanza + Date)
    @Query("SELECT b FROM Booking b WHERE b.room.roomType = :roomType " +
           "AND b.checkIn >= :startDate AND b.checkOut <= :endDate")
    List<Booking> findBookingsByFilter(
            @Param("roomType") String roomType,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    // 4. AGGIUNTA HANDOVER: Condizione multipla + Ordinamento decrescente (Sorting)
    @Query("SELECT b FROM Booking b WHERE b.guest.id = :guestId AND b.totalPrice > :minPrice ORDER BY b.totalPrice DESC")
    List<Booking> findExpensiveBookingsByGuest(
            @Param("guestId") Long guestId,
            @Param("minPrice") BigDecimal minPrice
    );

    // 5. AGGIUNTA HANDOVER: Aggregazione monetaria (SUM) per calcolare i ricavi di una stanza
    @Query("SELECT SUM(b.totalPrice) FROM Booking b WHERE b.room.id = :roomId")
    BigDecimal calculateTotalRevenueByRoom(@Param("roomId") Long roomId);

    // 6. AGGIUNTA HANDOVER: Aggregazione complessa (AVG) per calcolare la spesa media gestita da un utente/staff
    @Query("SELECT AVG(b.totalPrice) FROM Booking b WHERE b.user.id = :userId")
    BigDecimal calculateAverageBookingPriceByUser(@Param("userId") Long userId);
}