package com.example.miobackend.service;

import com.example.miobackend.entity.Room;
import java.math.BigDecimal;
import java.util.List;

public interface RoomService {
    List<Room> findAll();
    List<Room> getAvailableRooms();
    List<Room> searchRooms(String type, BigDecimal maxPrice);
    Room save(Room room);
    Room update(Long id, Room room);
    void delete(Long id);
}