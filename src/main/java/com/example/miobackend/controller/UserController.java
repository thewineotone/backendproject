package com.example.miobackend.controller;

import com.example.miobackend.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @PersistenceContext
    private EntityManager entityManager;

    // Cartella del server dove verranno salvate le immagini di test
    private static final String UPLOAD_DIRECTORY = System.getProperty("user.dir") + "/uploads/";

    @PostMapping("/profile-image")
    @Transactional
    public ResponseEntity<?> uploadProfileImage(@RequestParam("file") MultipartFile file) {
        // Recuperiamo in modo sicuro l'email dell'utente loggato dal contesto JWT di Spring Security
        String currentEmail = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Errore: Il file selezionato è vuoto!"));
        }

        try {
            // Crea la cartella uploads se non esiste
            File directory = new File(UPLOAD_DIRECTORY);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            // Genera un nome unico per il file usando il timestamp
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path path = Paths.get(UPLOAD_DIRECTORY + fileName);
            
            // Salva il file sul disco fisso del server
            Files.write(path, file.getBytes());

            // Aggiorna il percorso stringa dell'immagine nel database tramite query nativa
            int updatedRows = entityManager.createNativeQuery(
                "UPDATE users SET profile_image = ? WHERE email = ?"
            )
            .setParameter(1, "/uploads/" + fileName)
            .setParameter(2, currentEmail)
            .executeUpdate();

            if (updatedRows > 0) {
                return ResponseEntity.ok(Map.of(
                    "message", "Immagine del profilo aggiornata con successo!",
                    "path", "/uploads/" + fileName
                ));
            } else {
                return ResponseEntity.badRequest().body(Map.of("message", "Errore: Utente autenticato non trovato nel database!"));
            }

        } catch (IOException e) {
            return ResponseEntity.status(500).body(Map.of("message", "Errore nel salvataggio dell'immagine sul server: " + e.getMessage()));
        }
    }
}
