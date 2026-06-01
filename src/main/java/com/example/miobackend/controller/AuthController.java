package com.example.miobackend.controller;

import com.example.miobackend.repository.UserRepository;
import com.example.miobackend.repository.RoleRepository;
import com.example.miobackend.security.JwtUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private JwtUtils jwtUtils;

    @PersistenceContext
    private EntityManager entityManager;

    @PostMapping("/register")
    @Transactional
    public ResponseEntity<?> registerUser(@RequestBody Map<String, Object> payload) {
        
        String email = (payload != null && payload.get("email") != null) ? (String) payload.get("email") : "receptionist_default@hotel.com";
        String password = (payload != null && payload.get("password") != null) ? (String) payload.get("password") : "passwordSicura123";

        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Errore: L'email è già in uso!"));
        }

        String formattedRoleName = "ROLE_RECEPTIONIST";
        entityManager.createNativeQuery(
            "INSERT INTO roles (name) VALUES (?) ON CONFLICT (name) DO NOTHING"
        ).setParameter(1, formattedRoleName).executeUpdate();

        Number roleIdNumber = (Number) entityManager.createNativeQuery(
            "SELECT id FROM roles WHERE name = ?"
        ).setParameter(1, formattedRoleName).getSingleResult();
        
        long roleId = roleIdNumber.longValue();

        try {
            Number personIdNumber = (Number) entityManager.createNativeQuery(
                "INSERT INTO persons (first_name, last_name) VALUES ('Laura', 'Bianchi') RETURNING id"
            ).getSingleResult();

            long personId = personIdNumber.longValue();

            // Sostituiti tutti i valori con i relativi segnaposto '?' per evitare disallineamenti
            entityManager.createNativeQuery(
                "INSERT INTO users (person_id, email, password, profile_image, employee_id, hire_date, role_id, first_name, last_name) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, 'Laura', 'Bianchi')"
            )
            .setParameter(1, personId)
            .setParameter(2, email)
            .setParameter(3, password)
            .setParameter(4, "default.png")
            .setParameter(5, "EMP-" + System.currentTimeMillis())
            .setParameter(6, LocalDateTime.now())
            .setParameter(7, roleId)
            .executeUpdate();

            return ResponseEntity.ok(Map.of("message", "Utente registrato con successo!"));

        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "message", "Crash interno del database durante la scrittura",
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/login")
    @Transactional(readOnly = true)
    public ResponseEntity<?> loginUser(@RequestBody Map<String, String> payload) {
        String email = (payload != null) ? payload.get("email") : null;
        String password = (payload != null) ? payload.get("password") : null;

        if (email == null || password == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Errore: Email e password obbligatorie!"));
        }

        try {
            List<?> results = entityManager.createNativeQuery(
                "SELECT u.password, r.name FROM users u " +
                "JOIN roles r ON u.role_id = r.id " +
                "WHERE u.email = ?"
            )
            .setParameter(1, email)
            .getResultList();

            if (!results.isEmpty()) {
                Object[] row = (Object[]) results.get(0);
                String dbPassword = (String) row[0];
                String roleName = (String) row[1];

                if (password.equals(dbPassword)) {
                    String jwt = jwtUtils.generateJwtToken(email);
                    return ResponseEntity.ok(Map.of(
                        "message", "Login effettuato con successo!",
                        "token", jwt,
                        "role", roleName
                    ));
                }
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("message", "Errore nel database durante il login", "error", e.getMessage()));
        }

        return ResponseEntity.status(401).body(Map.of("message", "Credenziali errate o utente non trovato!"));
    }
}