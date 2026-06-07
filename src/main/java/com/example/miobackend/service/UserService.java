package com.example.miobackend.service;

import com.example.miobackend.entity.User;
import com.example.miobackend.entity.Role;
import com.example.miobackend.controller.RegisterRequest;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Optional;

public interface UserService {
    Optional<User> findByEmail(String email);
    List<User> findUserByRole(Role role);
    User registerUser(RegisterRequest registerRequest);
    String uploadProfileImage(String email, MultipartFile file); // Nuovo metodo aggiunto
}