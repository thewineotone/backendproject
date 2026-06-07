package com.example.miobackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Modificato: Rimosso l'exclude per consentire a Spring Security di attivarsi e agganciarsi alle nostre classi custom
@SpringBootApplication
public class MiobackendApplication {
    public static void main(String[] args) {    
        SpringApplication.run(MiobackendApplication.class, args);
    }
}