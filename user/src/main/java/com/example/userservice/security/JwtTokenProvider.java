package com.example.userservice.security;

import com.example.userservice.user.dto.TokenGenerationResult;
import com.example.userservice.user.entity.User;
import com.example.userservice.user.service.UserService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Component responsible for generating JWT tokens for authenticated users.
 * 
 * Tokens include user email, userId, roles/permissions, and expiration.
 */
@Component
public class JwtTokenProvider {

    private final String jwtSecret;
    private final long jwtExpirationMs;
    private final UserService userService;

    @Autowired
    public JwtTokenProvider(org.springframework.core.env.Environment env, UserService userService) {
        this.jwtSecret = env.getProperty("token.secret");
        this.jwtExpirationMs = Long.parseLong(env.getProperty("token.expiration_time", "86400000"));
        this.userService = userService;
    }

    /**
     * Generates a JWT token for the authenticated user.
     *
     * @param authentication The Spring Security authentication object
     * @return TokenGenerationResult containing the JWT token and user details
     */
    public TokenGenerationResult generateToken(Authentication authentication) {
        List<String> authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        byte[] secretKeyBytes = Base64.getEncoder().encode(jwtSecret.getBytes());
        SecretKey secretKey = Keys.hmacShaKeyFor(secretKeyBytes);

        // Fetch userId by email (authentication.getName())
        String email = authentication.getName();
        User user = userService.findUserEntityByEmail(email).orElseThrow(
            () -> new RuntimeException("User not found with email: " + email)
        );

        String token = Jwts.builder()
                .setSubject(authentication.getName())
                .claim("userId", user.getId().toString())
                .claim("scope", authorities)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();

        return new TokenGenerationResult(token, user);
    }
}

