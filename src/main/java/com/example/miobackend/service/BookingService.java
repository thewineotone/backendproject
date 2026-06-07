package com.example.miobackend.service;

import com.example.miobackend.entity.Booking;
import java.util.List;

public interface BookingService {
    
    Booking saveBooking(Booking booking);
    
    List<Booking> getBookingsByUserId(Long userId);
}