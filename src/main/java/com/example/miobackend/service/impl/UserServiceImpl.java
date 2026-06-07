package com.example.miobackend.service.impl;

import com.example.miobackend.entity.User;
import com.example.miobackend.entity.Role;
import com.example.miobackend.controller.RegisterRequest;
import com.example.miobackend.repository.UserRepository;
import com.example.miobackend.repository.RoleRepository;
import com.example.miobackend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime; // IMPORT FONDAMENTALE AGGIUNTO
import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final BCryptPasswordEncoder passwordEncoder; 
    
    private static final String UPLOAD_DIRECTORY = System.getProperty("user.dir") + "/uploads/";

    @Autowired
    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findUserByRole(Role role) {
        if (role == null || role.getName() == null) {
            return List.of();
        }
        return userRepository.findActiveUsersByRole(role.getName());
    }

    @Override
    @Transactional
    public User registerUser(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Errore: L'email è già in uso!");
        }

        String targetRole = (request.getRole() != null) ? request.getRole() : "ROLE_RECEPTIONIST";
        Role role = roleRepository.findByName(targetRole)
                .orElseGet(() -> {
                    Role newRole = new Role();
                    newRole.setName(targetRole);
                    return roleRepository.save(newRole);
                });

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName() != null ? request.getFirstName() : "Laura");
        user.setLastName(request.getLastName() != null ? request.getLastName() : "Bianchi");
        user.setProfileImage("default.png");
        user.setEmployeeId("EMP-" + System.currentTimeMillis());
        user.setRole(role);

        // Allineato a LocalDateTime richiesto da User.java
        user.setHireDate(LocalDateTime.now());

        return userRepository.save(user);
    }

    @Override
    @Transactional
    public String uploadProfileImage(String email, MultipartFile file) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Errore: Utente autenticato non trovato nel database!"));

        try {
            File directory = new File(UPLOAD_DIRECTORY);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path path = Paths.get(UPLOAD_DIRECTORY + fileName);
            Files.write(path, file.getBytes());

            String relativePath = "/uploads/" + fileName;
            user.setProfileImage(relativePath);
            userRepository.save(user);

            return relativePath;
        } catch (Exception e) {
            throw new RuntimeException("Errore nel salvataggio dell'immagine sul server: " + e.getMessage());
        }
    }
}