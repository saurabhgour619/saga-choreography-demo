package com.moviebooking.seat.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI/Swagger configuration.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI seatServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Seat Service API")
                        .description("Seat Service - Manages seat reservations using Saga Choreography")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Movie Booking Team")
                                .email("support@moviebooking.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")));
    }
}
