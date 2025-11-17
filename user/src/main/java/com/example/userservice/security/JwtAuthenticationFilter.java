package com.example.userservice.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import java.io.IOException;
import java.util.Collection;

/**
 * JWT Authentication Filter that intercepts requests and validates JWT tokens.
 * 
 * Extracts the JWT from the Authorization header, validates it, and sets up
 * the Spring Security context with user details.
 */
public class JwtAuthenticationFilter extends BasicAuthenticationFilter {
    
    private Environment environment;

    public JwtAuthenticationFilter(AuthenticationManager authManager, Environment environment) {
        super(authManager);
        this.environment = environment;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req,
                                    HttpServletResponse res,
                                    FilterChain chain) throws IOException, ServletException {

        String header = req.getHeader(environment.getProperty("authorization.token.header.name"));

        if (header == null || !header.startsWith(environment.getProperty("authorization.token.header.prefix"))) {
            chain.doFilter(req, res);
            return;
        }

        UsernamePasswordAuthenticationToken authentication = getAuthentication(req);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        chain.doFilter(req, res);
    }

    /**
     * Extracts and validates JWT token from the request, then creates an authentication object.
     *
     * @param request The HTTP request
     * @return UsernamePasswordAuthenticationToken with user details
     */
    private UsernamePasswordAuthenticationToken getAuthentication(HttpServletRequest request) {
        String authorizationHeader = request.getHeader(environment.getProperty("authorization.token.header.name"));

        if (authorizationHeader == null) {
            return null;
        }

        String token = authorizationHeader.replace(environment.getProperty("authorization.token.header.prefix"), "").trim();

        try {
            JwtClaimsParser jwtClaimsParser = new JwtClaimsParser(token, environment.getProperty("token.secret"));
            String subject = jwtClaimsParser.getJwtSubject();
            Collection<? extends GrantedAuthority> userAuthorities = jwtClaimsParser.getUserAuthorities();
            String userId = jwtClaimsParser.getUserId();

            UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(subject, null, userAuthorities);
            authentication.setDetails(userId);

            return authentication;
        } catch (Exception e) {
            // Log the exception and return null (authentication fails)
            return null;
        }
    }
}

