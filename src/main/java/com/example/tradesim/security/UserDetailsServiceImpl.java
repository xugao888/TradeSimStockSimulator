package com.example.tradesim.security;

import com.example.tradesim.entity.User;
import com.example.tradesim.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * UserDetailsServiceImpl tells Spring Security how to load a user from our database.
 * This class is used in two places:
 * 1. JwtFilter — loads user after validating the JWT token
 * 2. Spring Security's AuthenticationManager — used during form-based auth
 */

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        // Convert User entity to Spring Security's UserDetails format
        // Spring Security's User.withUsername() is a builder pattern
        // We pass the hashed password — Spring Security handles comparison
        // roles("USER") grants basic user role — used for authorization rules
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword()) // the BCrypt hashed password
                .roles("USER")
                .build();
    }


}
