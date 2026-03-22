package com.demo.gateway.filter;

import com.demo.gateway.util.JwtUtil;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthFilter implements GlobalFilter, Ordered {

    // Paths that bypass JWT validation entirely.
    // POST /auth/token must be open — it's how clients get a token.
    private static final List<String> PUBLIC_PATHS = List.of("/auth/");
    private final JwtUtil jwtUtil;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange,
                             GatewayFilterChain chain) {

        String path = exchange.getRequest().getPath().toString();

        // Skip validation for public paths
        if (PUBLIC_PATHS.stream().anyMatch(path::startsWith)) {
            return chain.filter(exchange);
        }

        // Extract Authorization header
        String authHeader = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("Missing or malformed Authorization header for path: {}", path);
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String token = authHeader.substring(7); // strip "Bearer "

        try {
            String username = jwtUtil.extractUsername(token);
            log.info("Authenticated request from username={} to path={}", username, path);

            // Inject X-User-Id into the request headers before forwarding.
            // Downstream services (service-a) read this header directly —
            // they never need to parse JWT themselves.
            // This is the standard pattern in gateway-based architectures.
            ServerWebExchange modifiedRequest = exchange.mutate()
                    .request(r -> r.header("X-User-Name", username))
                    .build();

            return chain.filter(modifiedRequest);

        } catch (JwtException e) {
            log.warn("Invalid JWT token for path={}: {}", path, e.getMessage());
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
    }

    // Lower number = higher priority.
    // 0 means this filter runs before any route filters.
    @Override
    public int getOrder() {
        return 0;
    }
}