package com.example.orderservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.ForwardedHeaderFilter;

/**
 * Configuration for OpenAPI/Swagger documentation.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Creates OpenAPI configuration for order service.
     *
     * @return OpenAPI configuration
     */
    @Bean
    public OpenAPI orderServiceOpenAPI() {
        OpenAPI openAPI = new OpenAPI()
                .info(new Info()
                        .title("Order Service API")
                        .description("Microservice for order management in the E-MI platform")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("E-MI Development Team")
                                .email("dev@emi.com")
                                .url("https://emi.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .addSecurityItem(new io.swagger.v3.oas.models.security.SecurityRequirement().addList("BearerAuth"))
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes("BearerAuth",
                                new io.swagger.v3.oas.models.security.SecurityScheme()
                                        .type(io.swagger.v3.oas.models.security.SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .name("Authorization")
                                        .in(io.swagger.v3.oas.models.security.SecurityScheme.In.HEADER)
                                        .description("Enter JWT token as: Bearer {token}")));

        // Relative base so API Gateway stage prefixes (e.g., /dev) are preserved
        openAPI.addServersItem(new Server().url("../order-service"));

        return openAPI;
    }

    @Bean
    public ForwardedHeaderFilter forwardedHeaderFilter() {
        return new ForwardedHeaderFilter();
    }
}