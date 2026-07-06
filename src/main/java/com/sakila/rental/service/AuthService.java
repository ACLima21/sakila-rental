package com.sakila.rental.service;

import com.sakila.rental.dto.request.LoginRequest;
import com.sakila.rental.dto.request.RegisterRequest;
import com.sakila.rental.dto.response.AuthResponse;
import com.sakila.rental.entity.Role;
import com.sakila.rental.entity.User;
import com.sakila.rental.exception.DuplicateResourceException;
import com.sakila.rental.exception.ResourceNotFoundException;
import com.sakila.rental.repository.RoleRepository;
import com.sakila.rental.repository.UserRepository;
import com.sakila.rental.security.JwtUtil;
import com.sakila.rental.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    /**
     * Public self-registration always creates a USER account. Administrator
     * accounts are provisioned separately (see database/schema.sql seed
     * data) so a public endpoint can never be used to mint an ADMIN.
     * The password is BCrypt-hashed before it ever touches the database.
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsernameIgnoreCase(request.getUsername())) {
            throw new DuplicateResourceException("Username '" + request.getUsername() + "' is already taken");
        }

        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Default USER role is not configured. Run database/schema.sql first."));

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setActive(true);
        user.setRole(userRole);
        user.setCreatedAt(LocalDateTime.now());
        user = userRepository.save(user);

        String token = jwtUtil.generateToken(user.getUsername(), userRole.getName());
        return new AuthResponse(token, user.getUsername(), userRole.getName());
    }

    /**
     * Delegates the actual username/password comparison to Spring
     * Security's AuthenticationManager, which uses CustomUserDetailsService
     * to load the stored BCrypt hash and PasswordEncoder.matches() to
     * compare it against the submitted plain-text password. A wrong
     * password results in BadCredentialsException (-> HTTP 401), and the
     * plain-text password is never logged or echoed back anywhere.
     */
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        String role = principal.getUser().getRole().getName();
        String token = jwtUtil.generateToken(principal.getUsername(), role);
        return new AuthResponse(token, principal.getUsername(), role);
    }
}
