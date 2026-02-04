package com.bank.auth.controller;

import com.bank.auth.model.User;
import com.bank.auth.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final String secret;

    public AuthController(UserRepository userRepository, @Value("${security.jwt.secret}") String secret) {
        this.userRepository = userRepository;
        this.secret = secret;
    }

    @PostMapping("/register")
    public User register(@RequestBody User user) {
        user.setPasswordHash(encoder.encode(user.getPasswordHash()));
        user.setStatus("ACTIVE");
        return userRepository.save(user);
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        String password = payload.get("password");
        var user = userRepository.findByEmail(email).orElseThrow();
        String stored = user.getPasswordHash();
        boolean matches;
        if (stored != null && (stored.startsWith("$2a$") || stored.startsWith("$2b$") || stored.startsWith("$2y$"))) {
            matches = encoder.matches(password, stored);
        } else {
            // Dev-only fallback for seeded users; remove for production
            matches = stored != null && stored.equals(password);
        }
        if (!matches) {
            throw new RuntimeException("Invalid credentials");
        }
        Instant now = Instant.now();
        String token = Jwts.builder()
                .setIssuer("bank-auth")
                .setAudience("bank-services")
                .setSubject(user.getId().toString())
                .claim("role", user.getRole())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plusSeconds(3600)))
                .signWith(SignatureAlgorithm.HS256, secret.getBytes(StandardCharsets.UTF_8))
                .compact();
        return Map.of("token", token);
    }
}
