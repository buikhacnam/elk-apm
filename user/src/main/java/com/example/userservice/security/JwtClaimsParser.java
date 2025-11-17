package com.example.userservice.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwt;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Utility class for parsing and extracting claims from JWT tokens.
 * 
 * Used by the authentication filter to extract user information from the JWT.
 */
public class JwtClaimsParser {

    private Jwt<?, ?> jwtObject;

    public JwtClaimsParser(String jwt, String secretToken) {
        this.jwtObject = parseJwt(jwt, secretToken);
    }

    /**
     * Parses and validates a JWT token.
     *
     * @param jwtString The JWT token string
     * @param secretToken The secret key used to sign the token
     * @return Parsed JWT object
     */
    private Jwt<?, ?> parseJwt(String jwtString, String secretToken) {
        byte[] secretKeyBytes = Base64.getEncoder().encode(secretToken.getBytes());
        SecretKey secretKey = Keys.hmacShaKeyFor(secretKeyBytes);

        JwtParser jwtParser = Jwts.parser()
                .verifyWith(secretKey)
                .build();

        return jwtParser.parse(jwtString);
    }

    /**
     * Extracts user authorities (roles and permissions) from the JWT.
     *
     * @return Collection of granted authorities
     */
    public Collection<? extends GrantedAuthority> getUserAuthorities() {
        Collection<String> scopes = ((Claims) jwtObject.getPayload()).get("scope", List.class);
        return scopes.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
    }

    /**
     * Extracts the subject (email) from the JWT.
     *
     * @return User email
     */
    public String getJwtSubject() {
        return ((Claims) jwtObject.getPayload()).getSubject();
    }

    /**
     * Extracts the userId from the JWT claims.
     *
     * @return User ID as a string
     */
    public String getUserId() {
        return ((Claims) jwtObject.getPayload()).get("userId", String.class);
    }
}

