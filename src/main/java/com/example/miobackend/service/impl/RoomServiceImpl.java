package com.example.miobackend.service.impl;

import com.example.miobackend.entity.Room;
import com.example.miobackend.repository.RoomRepository;
import com.example.miobackend.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    @Transactional(readOnly = true)
    public List<Room> findAll() {
        return roomRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Room> getAvailableRooms() {
        return roomRepository.findByAvailableTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Room> searchRooms(String type, BigDecimal maxPrice) {
        return roomRepository.findByRoomTypeAndMaxPrice(type, maxPrice);
    }

    @Override
    @Transactional
    public Room save(Room room) {
        return roomRepository.save(room);
    }

    @Override
    @Transactional
    public Room update(Long id, Room roomDetails) {
        if (!roomRepository.existsById(id)) {
            throw new RuntimeException("Camera non trovata con ID: " + id);
        }
        roomDetails.setId(id);
        return roomRepository.save(roomDetails);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Camera non trovata con ID: " + id));
        roomRepository.delete(room);
    }
}