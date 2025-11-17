package com.example.userservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.ForwardedHeaderFilter;

/**
 * OpenAPI/Swagger configuration for API documentation.
 * 
 * Configures Swagger UI with JWT Bearer authentication support.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";
        
        OpenAPI openAPI = new OpenAPI()
            .info(new Info()
                .title("User Service API")
                .version("1.0")
                .description("User Service API for user management, authentication, and authorization in the e-commerce microservices platform")
                .contact(new Contact()
                    .name("E-commerce Platform Team")
                    .email("team@example.com")))
            .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
            .components(new io.swagger.v3.oas.models.Components()
                .addSecuritySchemes(securitySchemeName, 
                    new SecurityScheme()
                        .name(securitySchemeName)
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("Enter JWT token obtained from /api/v1/users/login")));

        // Use a relative server URL so reverse proxies with stage prefixes (e.g., /dev) work
        // Resolves to:
        // - /dev/user-service on AWS behind API Gateway stage
        // - /user-service when running locally
        openAPI.addServersItem(new Server().url("../user-service"));

        return openAPI;
    }

    @Bean
    public ForwardedHeaderFilter forwardedHeaderFilter() {
        return new ForwardedHeaderFilter();
    }
}

