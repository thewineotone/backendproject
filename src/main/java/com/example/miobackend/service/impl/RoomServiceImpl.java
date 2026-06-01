package com.example.miobackend.service.impl;

import com.example.miobackend.entity.Room;
import com.example.miobackend.repository.RoomRepository;
import com.example.miobackend.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;

    @Autowired
    public RoomServiceImpl(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @Override
    public List<Room> findAll() {
        return roomRepository.findAll();
    }

    @Override
    public List<Room> getAvailableRooms() {
        return roomRepository.findByAvailableTrue();
    }

    @Override
    public List<Room> searchRooms(String type, BigDecimal maxPrice) {
        return roomRepository.findByRoomTypeAndMaxPrice(type, maxPrice);
    }

    @Override
    public Room save(Room room) {
        // Salva effettivamente l'entità nel database tramite JPA
        return roomRepository.save(room);
    }
}