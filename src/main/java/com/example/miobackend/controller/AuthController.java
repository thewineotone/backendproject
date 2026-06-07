package com.example.miobackend.controller;

import com.example.miobackend.entity.User;
import com.example.miobackend.security.JwtUtils;
import com.example.miobackend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserService userService;
    private final JwtUtils jwtUtils;
    private final BCryptPasswordEncoder passwordEncoder;

    // Modificato: Constructor Injection pulita che elimina la creazione manuale di componenti
    @Autowired
    public AuthController(UserService userService, JwtUtils jwtUtils, BCryptPasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.jwtUtils = jwtUtils;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest registerRequest) {
        if (registerRequest.getEmail() == null || registerRequest.getPassword() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Errore: Email e password obbligatorie!"));
        }
        try {
            userService.registerUser(registerRequest);
            return ResponseEntity.ok(Map.of("message", "Utente registrato con successo!"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("message", "Errore interno", "error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginRequest loginRequest) {
        if (loginRequest.getEmail() == null || loginRequest.getPassword() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Errore: Campi obbligatori!"));
        }
        try {
            Optional<User> userOpt = userService.findByEmail(loginRequest.getEmail());
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                if (passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
                    
                    // 1. Determiniamo prima il ruolo associato all'utente
                    String role = user.getRole() != null ? user.getRole().getName() : "ROLE_GUEST";
                    
                    // 2. CORRETTO: Passiamo sia e-mail che ruolo alla nuova firma del metodo di generazione del token
                    String jwt = jwtUtils.generateJwtToken(user.getEmail(), role);
                    
                    return ResponseEntity.ok(Map.of("message", "Login OK", "token", jwt, "role", role));
                }
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("message", "Errore DB", "error", e.getMessage()));
        }
        return ResponseEntity.status(401).body(Map.of("message", "Credenziali errate!"));
    }
}