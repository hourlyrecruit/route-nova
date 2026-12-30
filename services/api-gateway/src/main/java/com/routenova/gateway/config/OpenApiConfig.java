package com.routenova.gateway.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.Operation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI gatewayOpenAPI() {
        Paths paths = new Paths();
        add(paths, "/api/v1/auth/**", "Auth endpoints (proxied to user-service)");
        add(paths, "/api/v1/users/**", "User profile endpoints (proxied to user-service)");
        add(paths, "/api/v1/.well-known/jwks.json", "JWKS endpoint (proxied to user-service)");
        add(paths, "/api/v1/search/**", "Search endpoints (proxied to search-service)");
        add(paths, "/api/v1/operators/**", "Operator endpoints (proxied to operator-service)");
        add(paths, "/api/v1/seats/**", "Seat endpoints (proxied to seat-service)");
        add(paths, "/api/v1/bookings/**", "Booking endpoints (proxied to booking-service)");
        add(paths, "/api/v1/payments/**", "Payment endpoints (proxied to payment-service)");
        add(paths, "/api/v1/tracking/**", "Tracking endpoints (proxied to tracking-service)");
        add(paths, "/api/v1/notifications/**", "Notification endpoints (proxied to notification-service)");
        add(paths, "/api/v1/analytics/**", "Analytics endpoints (proxied to analytics-module)");
        add(paths, "/api/v1/ai/**", "AI recommendation endpoints (proxied to ai-module)");

        return new OpenAPI()
            .info(new Info()
                .title("Route Nova API Gateway")
                .version("v1")
                .description("Gateway routes. Each path is proxied to its owning microservice."))
            .paths(paths)
            .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
            .components(new Components().addSecuritySchemes("bearerAuth",
                new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
    }

    private void add(Paths paths, String pattern, String summary) {
        Operation op = new Operation().summary(summary).addTagsItem("Gateway");
        PathItem item = new PathItem().get(op).post(op).put(op).patch(op).delete(op);
        paths.addPathItem(pattern, item);
    }
}