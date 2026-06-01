package com.example.miobackend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@Table(name = "guests")
@PrimaryKeyJoinColumn(name = "person_id") // Lega la chiave primaria di 'guests' a quella di 'persons'
public class Guest extends Person {

    @NotBlank
    @Column(name = "passport_number", unique = true)
    private String passportNumber;

    @Column(name = "loyalty_points")
    private Integer loyaltyPoints;

    @Lob
    @Column(name = "notes_on_preferences")
    private String notesOnPreferences;

    // Costruttore vuoto richiesto da JPA
    public Guest() {}

    // Costruttore completo unificato e corretto per ereditarietà
    public Guest(String firstName, String lastName, LocalDateTime dateOfBirth, String address,
                 String phone, String passportNumber, Integer loyaltyPoints, String notesOnPreferences) {
        // Assegnazione dei campi ereditati da Person tramite i relativi setter pubblici
        this.setFirstName(firstName);
        this.setLastName(lastName);
        this.setDateOfBirth(dateOfBirth);
        this.setAddress(address);
        this.setPhone(phone);
        
        // Assegnazione dei campi nativi di Guest
        this.passportNumber = passportNumber;
        this.loyaltyPoints = loyaltyPoints;
        this.notesOnPreferences = notesOnPreferences;
    }

    // Getter e Setter
    public String getPassportNumber() {
        return passportNumber;
    }

    public void setPassportNumber(String passportNumber) {
        this.passportNumber = passportNumber;
    }

    public Integer getLoyaltyPoints() {
        return loyaltyPoints;
    }

    public void setLoyaltyPoints(Integer loyaltyPoints) {
        this.loyaltyPoints = loyaltyPoints;
    }

    public String getNotesOnPreferences() {
        return notesOnPreferences;
    }

    public void setNotesOnPreferences(String notesOnPreferences) {
        this.notesOnPreferences = notesOnPreferences;
    }
}