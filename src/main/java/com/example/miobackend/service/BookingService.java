package com.example.miobackend.service;

import com.example.miobackend.entity.Booking;
import java.util.List;

public interface BookingService {
    
    // Salva una nuova prenotazione nel sistema
    Booking saveBooking(Booking booking);
    
    // Recupera lo storico completo delle prenotazioni associate a uno specifico utente
    List<Booking> getBookingsByUserId(Long userId);
}