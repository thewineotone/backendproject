package com.example.miobackend.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtils {

    @Value("${JWT_secret:chiaveSegretaSuperSicuraLungaAlMeno256BitPerMioBackend2026!}")
    private String jwtSecret;

    private final int jwtExpirationMs = 86400000; // 24 ore

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    // Modificato: Ora accetta anche la stringa del ruolo (es. "ROLE_ADMIN")
    public String generateJwtToken(String email, String role) {
        return Jwts.builder()
                .setSubject(email)
                .claim("role", role) // Inserito il ruolo come claim personalizzato (Evita query ripetitive al DB)
                .setIssuedAt(new Date())
                .setExpiration(new Date((new Date()).getTime() + jwtExpirationMs))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String getUserNameFromJwtToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    // Aggiunto: Metodo di utility rapido se si vuole estrarre il ruolo dal token senza toccare il database
    public String getRoleFromJwtToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .get("role", String.class);
    }

    public boolean validateJwtToken(String authToken) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(authToken); 
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            System.out.println("Errore di validazione del token: " + e.getMessage());
        }
        return false;
    }
}