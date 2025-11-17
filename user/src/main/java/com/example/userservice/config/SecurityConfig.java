package com.example.userservice.config;

import com.example.userservice.filter.CorrelationIdFilter;
import com.example.userservice.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security configuration for the User Service.
 * 
 * Configures Spring Security with:
 * - JWT authentication
 * - Stateless sessions
 * - Method-level security (@PreAuthorize)
 * - BCrypt password encoding
 */
@EnableMethodSecurity(prePostEnabled = true)
@EnableWebSecurity
@Configuration
public class SecurityConfig {

    private final Environment environment;
    private final UserDetailsService userDetailsService;

    @Autowired
    public SecurityConfig(Environment environment, UserDetailsService userDetailsService) {
        this.environment = environment;
        this.userDetailsService = userDetailsService;
    }

    /**
     * Creates CorrelationIdFilter bean.
     * Registered manually in security filter chain to ensure it runs before security filters.
     */
    @Bean
    public CorrelationIdFilter correlationIdFilter() {
        String correlationIdHeader = environment.getProperty("correlation.id.header", "X-Correlation-ID");
        CorrelationIdFilter filter = new CorrelationIdFilter();
        filter.setCorrelationIdHeader(correlationIdHeader);
        return filter;
    }

    /**
     * Configures HTTP security with JWT authentication.
     */
    @Bean
    public SecurityFilterChain filterChain(
        HttpSecurity http,
        UserDetailsService userDetailsService,
        PasswordEncoder passwordEncoder,
        CorrelationIdFilter correlationIdFilter
    ) throws Exception {

        AuthenticationManagerBuilder authenticationManagerBuilder = http
                .getSharedObject(AuthenticationManagerBuilder.class);
        authenticationManagerBuilder
                .userDetailsService(userDetailsService)
                .passwordEncoder(passwordEncoder);

        AuthenticationManager authenticationManager = authenticationManagerBuilder.build();

        http
                .csrf((csrf) -> csrf.disable())
                .authorizeHttpRequests((authz) -> authz
                        // Public endpoints
                        .requestMatchers("/api/v1/users/register", "/api/v1/users/login").permitAll()
                        .requestMatchers("/actuator/**").permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/api-docs/**", "/v3/api-docs/**").permitAll()
                        // All other requests require authentication
                        .anyRequest().authenticated())
                .addFilterBefore(correlationIdFilter, org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class)
                .addFilter(new JwtAuthenticationFilter(authenticationManager, environment))
                .authenticationManager(authenticationManager)
                .sessionManagement((session) -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        return http.build();
    }

    /**
     * Authentication Manager bean for handling user authentication.
     */
    @Bean
    public AuthenticationManager authenticationManager(
        HttpSecurity http, 
        UserDetailsService userDetailsService, 
        PasswordEncoder passwordEncoder
    ) throws Exception {
        AuthenticationManagerBuilder authenticationManagerBuilder = http.getSharedObject(AuthenticationManagerBuilder.class);
        authenticationManagerBuilder
            .userDetailsService(userDetailsService)
            .passwordEncoder(passwordEncoder);
        return authenticationManagerBuilder.build();
    }

}

