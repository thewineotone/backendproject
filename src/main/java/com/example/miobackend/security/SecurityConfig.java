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
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; // Inserito l'import mancante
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
                // 1. Rotte pubbliche
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/actuator/**").permitAll()
                
                // 2. Profilo Utente ed API Esterne
                .requestMatchers("/api/users/profile-image").authenticated()
                .requestMatchers("/api/external/**").hasAnyAuthority("ROLE_GUEST", "ROLE_RECEPTIONIST", "ROLE_ADMIN")
                
                // 3. Statistiche Aziendali (Solo Staff)
                .requestMatchers("/api/stats/**").hasAnyAuthority("ROLE_RECEPTIONIST", "ROLE_ADMIN")
                
                // 4. Regole di Accesso Camere (RBAC)
                .requestMatchers(HttpMethod.GET, "/api/rooms/**").hasAnyAuthority("ROLE_GUEST", "ROLE_RECEPTIONIST", "ROLE_ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/rooms/**").hasAnyAuthority("ROLE_RECEPTIONIST", "ROLE_ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/rooms/**").hasAnyAuthority("ROLE_RECEPTIONIST", "ROLE_ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/rooms/**").hasAuthority("ROLE_ADMIN")
                
                .anyRequest().authenticated()
            );

        // Iniezione dell'unico filtro JWT valido
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    // CORREZIONE: Aggiunto il Bean globale per BCryptPasswordEncoder richiesto dall'architettura IoC
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}