package com.example.miobackend.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtils {

    private final String jwtSecretFallback = "chiaveSegretaSuperSicuraLungaAlMeno256BitPerMioBackend2026!";
    private final int jwtExpirationMsFallback = 86400000; // 24 ore

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecretFallback.getBytes(StandardCharsets.UTF_8));
    }

    public String generateJwtToken(String email) {
        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date((new Date()).getTime() + jwtExpirationMsFallback))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String getUserNameFromJwtToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token) // Corretto qui
                .getBody()
                .getSubject();
    }

    public boolean validateJwtToken(String authToken) {
        try {
            // Corretto: parseClaimsJws gestisce i token firmati (JWS), evitando il crash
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