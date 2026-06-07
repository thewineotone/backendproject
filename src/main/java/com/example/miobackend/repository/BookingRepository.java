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


    List<Booking> findByUserId(Long userId);

 
    List<Booking> findByCheckInGreaterThanEqualAndCheckOutLessThanEqual(LocalDateTime start, LocalDateTime end);


    long countByRoomId(Long roomId);


    @Query("SELECT b FROM Booking b WHERE b.room.roomType = :roomType " +
           "AND b.checkIn >= :startDate AND b.checkOut <= :endDate")
    List<Booking> findBookingsByFilter(
            @Param("roomType") String roomType,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );


    @Query("SELECT b FROM Booking b WHERE b.guest.id = :guestId AND b.totalPrice > :minPrice ORDER BY b.totalPrice DESC")
    List<Booking> findExpensiveBookingsByGuest(
            @Param("guestId") Long guestId,
            @Param("minPrice") BigDecimal minPrice
    );

    @Query("SELECT SUM(b.totalPrice) FROM Booking b WHERE b.room.id = :roomId")
    BigDecimal calculateTotalRevenueByRoom(@Param("roomId") Long roomId);

    @Query("SELECT AVG(b.totalPrice) FROM Booking b WHERE b.user.id = :userId")
    BigDecimal calculateAverageBookingPriceByUser(@Param("userId") Long userId);
}