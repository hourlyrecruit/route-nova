package com.routenova.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class AuthHeaderFilter implements GlobalFilter, Ordered {

    public static final String USER_ID_HEADER = "X-User-Id";
    public static final String USER_ROLE_HEADER = "X-User-Role";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        Mono<SecurityContext> contextMono = ReactiveSecurityContextHolder.getContext().cache();
        return contextMono.hasElement()
                .flatMap(has -> {
                    if (!has) {
                        return chain.filter(exchange);
                    }
                    return contextMono
                            .flatMap(ctx -> {
                                Authentication auth = ctx.getAuthentication();
                                if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
                                    String userId = jwt.getSubject();
                                    String role = jwt.getClaimAsString("role");
                                    ServerHttpRequest mutated = exchange.getRequest().mutate()
                                            .header(USER_ID_HEADER, userId == null ? "" : userId)
                                            .header(USER_ROLE_HEADER, role == null ? "" : role)
                                            .build();
                                    return chain.filter(exchange.mutate().request(mutated).build());
                                }
                                return chain.filter(exchange);
                            });
                });
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}