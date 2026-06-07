package com.example.miobackend.service.impl;

import com.example.miobackend.entity.Booking;
import com.example.miobackend.repository.BookingRepository;
import com.example.miobackend.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookingServiceImpl implements BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    // Modificato: Aggiunta annotazione per garantire l'atomicità della scrittura sul DB
    @Override
    @Transactional
    public Booking saveBooking(Booking booking) {
        return bookingRepository.save(booking);
    }

    // Modificato: Aggiunta transazionalità in modalità di sola lettura per ottimizzare le performance delle query SELECT
    @Override
    @Transactional(readOnly = true)
    public List<Booking> getBookingsByUserId(Long userId) {
        return bookingRepository.findByUserId(userId);
    }
}