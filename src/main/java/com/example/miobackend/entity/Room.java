package com.example.miobackend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "rooms")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "room_type")
    private String roomType;

    @Column(name = "max_price")
    private BigDecimal maxPrice;

    @Column(name = "room_number", nullable = false)
    private String roomNumber; // Mappatura della colonna obbligatoria

    private boolean available;

    // Costruttori
    public Room() {}

    public Room(String roomType, BigDecimal maxPrice, String roomNumber, boolean available) {
        this.roomType = roomType;
        this.maxPrice = maxPrice;
        this.roomNumber = roomNumber;
        this.available = available;
    }

    // Getter e Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }

    public BigDecimal getMaxPrice() { return maxPrice; }
    public void setMaxPrice(BigDecimal maxPrice) { this.maxPrice = maxPrice; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}