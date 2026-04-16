package com.example.tradesim.repository;

import com.example.tradesim.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * UserRepository handles all database operations for the User entity.
 */
public interface UserRepository extends JpaRepository<User, Long> {
    // Optional forces the caller to handle the case where no user is found
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
}
