package com.example.miobackend.service;

import com.example.miobackend.entity.User;
import com.example.miobackend.entity.Role;
import com.example.miobackend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // Metodo corretto: estrae il nome stringa dall'entità Role
    public List<User> findUserByRole(Role role) {
        if (role == null || role.getName() == null) {
            return List.of();
        }
        return userRepository.findActiveUsersByRole(role.getName());
    }
}