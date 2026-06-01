package com.example.miobackend.repository;

import com.example.miobackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Necessario per l'autenticazione JWT richiesta dall'Handover
    Optional<User> findByEmail(String email);

    // Aggiunto: Necessario per verificare se l'email esiste già in fase di registrazione
    boolean existsByEmail(String email);

    // Query aggiornata: confronta il nome della stringa dentro l'entità Role (es. "ROLE_ADMIN")
    @Query("SELECT u FROM User u WHERE u.role.name = :roleName ORDER BY u.hireDate DESC")
    List<User> findActiveUsersByRole(@Param("roleName") String roleName);
}