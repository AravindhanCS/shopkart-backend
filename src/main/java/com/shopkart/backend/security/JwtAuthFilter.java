package com.shopkart.backend.security;

import com.shopkart.backend.user.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.shopkart.backend.user.User;
import io.jsonwebtoken.JwtException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsServiceImpl userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // Step 1: Read the Authorization header
        final String authHeader = request.getHeader("Authorization");

        // Step 2: If no Bearer token exists, skip this filter entirely
        // The request will be rejected later by the SecurityFilterChain if the endpoint
        // is protected
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Step 3: Extract the JWT token (remove the "Bearer " prefix)
        final String jwt = authHeader.substring(7);

        try {

            final Long userId = jwtService.extractUserId(jwt);

            if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // Step 6: Load the full User from the database
                User user = userDetailsService.loadUserById(userId);

                // Step 7: Validate the token against the loaded user
                if (user.isEnabled() && jwtService.isTokenValid(jwt, user)) {

                    // Step 8: Create an Authentication token and set it in the SecurityContext
                    // This marks the current request as "authenticated"
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            user,
                            null, // credentials (null because JWT is stateless)
                            user.getAuthorities() // roles: ROLE_CUSTOMER, ROLE_ADMIN etc.
                    );

                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request));

                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (JwtException | IllegalArgumentException | UsernameNotFoundException ex) {
            SecurityContextHolder.clearContext();
        }

        // Step 9: Always continue the filter chain
        filterChain.doFilter(request, response);
    }
}
