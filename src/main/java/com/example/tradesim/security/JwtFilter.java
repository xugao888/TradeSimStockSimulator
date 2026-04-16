package com.example.tradesim.security;

import com.example.tradesim.security.JwtUtil;
import com.example.tradesim.security.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JwtFilter intercepts every incoming HTTP request and checks for a valid JWT token.
 * If a valid token is found:
 *   → extracts the username, loads the user, tells Spring Security they're authenticated
 *   → request continues to the controller
 * If no token or invalid token:
 *   → Spring Security sees an unauthenticated request
 *   → returns 403 Forbidden automatically for protected endpoints
 */

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil; // for token validation and parsing
    private final UserDetailsServiceImpl userDetailsService; // for loading user from database

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            try {
                if (jwtUtil.isTokenValid(token)) {
                    String username = jwtUtil.extractUsername(token);
                    UserDetails userDetails = userDetailsService
                            .loadUserByUsername(username);

                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities());

                    SecurityContextHolder.getContext()
                            .setAuthentication(authToken);
                }
            } catch (Exception e) {
                // Invalid token — just continue without setting authentication
                // Spring Security will return 403 automatically
            }
        }

        filterChain.doFilter(request, response);
    }
}