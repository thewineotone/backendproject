package com.example.miobackend.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) 
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) 
            .authorizeHttpRequests(auth -> auth
                // 1. Rotte pubbliche (Autenticazione e Monitoraggio)
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/actuator/**").permitAll()
                
                // 2. Rotta Caricamento Immagine Profilo (Qualsiasi utente autenticato: GUEST, RECEPTIONIST, ADMIN)
                .requestMatchers("/api/users/profile-image").authenticated()
                
                // 3. Rotte per API di Terze Parti (Meteo e Valuta accessibili a tutti i ruoli autenticati)
                .requestMatchers("/api/external/**").hasAnyAuthority("ROLE_GUEST", "ROLE_RECEPTIONIST", "ROLE_ADMIN")
                
                // 4. Rotta Statistiche Avanzate (Escluso il GUEST, accessibile solo a RECEPTIONIST e ADMIN)
                .requestMatchers("/api/stats/**").hasAnyAuthority("ROLE_RECEPTIONIST", "ROLE_ADMIN")
                
                // 5. Regole di Accesso Camere (I 3 Ruoli Distinti pienamente integrati)
                // Lettura (GET): Accessibile a tutti i loggati (incluso il nuovo ROLE_GUEST)
                .requestMatchers(HttpMethod.GET, "/api/rooms/**").hasAnyAuthority("ROLE_GUEST", "ROLE_RECEPTIONIST", "ROLE_ADMIN")
                
                // Scrittura/Modifica (POST, PUT): Solo il personale operativo dell'hotel
                .requestMatchers(HttpMethod.POST, "/api/rooms/**").hasAnyAuthority("ROLE_RECEPTIONIST", "ROLE_ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/rooms/**").hasAnyAuthority("ROLE_RECEPTIONIST", "ROLE_ADMIN")
                
                // Cancellazione (DELETE): Solo l'amministratore supremo del sistema
                .requestMatchers(HttpMethod.DELETE, "/api/rooms/**").hasAuthority("ROLE_ADMIN")
                
                // Chiusura totale di sicurezza per qualsiasi altra rotta
                .anyRequest().authenticated()
            );

        // Iniezione del filtro JWT prima del controllo standard di Spring
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
}