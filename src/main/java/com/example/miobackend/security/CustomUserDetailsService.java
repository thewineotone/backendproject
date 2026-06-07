package com.example.miobackend.security;

import com.example.miobackend.entity.User;
import com.example.miobackend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Cerchiamo l'utente sul database tramite il repository che abbiamo già validato
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utente non trovato con email: " + email));

        // Estraiamo il ruolo dell'utente (es. "ROLE_ADMIN")
        String roleName = user.getRole() != null ? user.getRole().getName() : "ROLE_GUEST";
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority(roleName);

        // Restituiamo l'oggetto UserDetails standard di Spring Security mappando i dati del nostro User
        return new org.springframework.security.core.userdetails.User (
                user.getEmail(),
                user.getPassword(),
                List.of(authority)
        );
    }
}