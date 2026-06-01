package com.example.miobackend.service;

import com.example.miobackend.entity.Booking;
import com.example.miobackend.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    public Booking saveBooking(Booking booking) {
        return bookingRepository.save(booking);
    }

    public Optional<Booking> getBookingsByUserId(Long userId) {
        return Optional.empty();
    }
}