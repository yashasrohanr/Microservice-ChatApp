package com.chatapp.ApiGateway.filter;

import com.chatapp.ApiGateway.util.JwtUtil;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Global Filter to validate JWTs on protected routes.
 * * If the token is valid, it injects the X-User-ID header for downstream services.
 * If the token is invalid or missing, it blocks the request with a 401 Unauthorized response,
 * UNLESS the path is /api/auth/login or /api/auth/register (public paths).
 */
@Component
public class JwtValidationFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;

    // Paths that do NOT require authentication
    private static final List<String> PUBLIC_PATHS = List.of(
            "/api/auth/login",
            "/api/auth/register"
    );

    public JwtValidationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }



    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        if(PUBLIC_PATHS.contains(path)) {
            // Allow request to proceed to the Auth Service without token check
            return chain.filter(exchange);
        }

        // 2. Path is protected - retrieve the Authorization header
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            // Token missing or malformed - reject the request
            return this.onError(exchange, "Missing or invalid Authorization header", HttpStatus.UNAUTHORIZED);
        }

        String token = authHeader.substring(7);

        if(!jwtUtil.validateToken(token)) {
            // Token invalid or expired - reject the request
            return this.onError(exchange, "Invalid or expired token", HttpStatus.UNAUTHORIZED);
        }

        String userId = jwtUtil.extractUsername(token);

        // Inject the trusted X-User-ID header for downstream microservices to use
        ServerHttpRequest modifiedRequest = request.mutate()
                .header("X-User-ID", userId)
                .build();

        // Pass the request (with the new header) down the filter chain
        return chain.filter(exchange.mutate().request(modifiedRequest).build());
    }

    /**
     * Helper method to stop the filter chain and return an error response.
     */
    private Mono<Void> onError(ServerWebExchange exchange, String err, HttpStatus httpStatus) {
        exchange.getResponse().setStatusCode(httpStatus);
        exchange.getResponse().getHeaders().add("Content-Type", "application/json");
        System.err.println("Gateway Authentication Failed: " + err);
        // Returns a JSON response body { "error": "..." }
        String responseBody = "{\"error\": \"" + err + "\"}";

        // Spring Cloud Gateway uses a reactive buffer for writing the body
        return exchange.getResponse().writeWith(
                Mono.just(exchange.getResponse().bufferFactory().wrap(responseBody.getBytes()))
        );
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
