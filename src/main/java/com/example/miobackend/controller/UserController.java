package com.example.miobackend.controller;

import com.example.miobackend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/profile-image")
    public ResponseEntity<?> uploadProfileImage(@RequestParam("file") MultipartFile file) {
        String currentEmail = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Errore: Il file selezionato è vuoto!"));
        }

        try {
            String savedPath = userService.uploadProfileImage(currentEmail, file);
            return ResponseEntity.ok(Map.of(
                "message", "Immagine del profilo aggiornata con successo!",
                "path", savedPath
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("message", "Errore interno del server", "error", e.getMessage()));
        }
    }
}