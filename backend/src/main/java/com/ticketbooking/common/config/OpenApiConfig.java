package com.ticketbooking.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Swagger UI: http://localhost:8080/swagger-ui.html */
@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI ticketBookingOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Ticket Booking API")
                .version("v1")
                .description("Browse events, hold seats and pay (mock) for event tickets."));
    }
}
