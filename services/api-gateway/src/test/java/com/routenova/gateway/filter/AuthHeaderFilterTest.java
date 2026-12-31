package com.routenova.gateway.filter;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import static org.assertj.core.api.Assertions.assertThat;

class AuthHeaderFilterTest {

    private final AuthHeaderFilter filter = new AuthHeaderFilter();

    @Test
    void passesThroughWhenNoAuthentication() {
        ServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/").build());
        GatewayFilterChain chain = ex -> {
            assertThat(ex.getRequest().getHeaders().getFirst(AuthHeaderFilter.USER_ID_HEADER)).isNull();
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();
    }

    @Test
    void propagatesUserIdAndRoleWhenJwtPresent() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .subject("user-123")
                .claim("role", "ADMIN")
                .build();
        Authentication auth = new JwtAuthenticationToken(jwt);
        auth.setAuthenticated(true);

        ServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/").build());
        GatewayFilterChain chain = ex -> {
            ServerHttpRequest request = ex.getRequest();
            assertThat(request.getHeaders().getFirst(AuthHeaderFilter.USER_ID_HEADER)).isEqualTo("user-123");
            assertThat(request.getHeaders().getFirst(AuthHeaderFilter.USER_ROLE_HEADER)).isEqualTo("ADMIN");
            return Mono.empty();
        };

        filter.filter(exchange, chain)
                .contextWrite(ReactiveSecurityContextHolder.withAuthentication(auth))
                .block();
    }
}