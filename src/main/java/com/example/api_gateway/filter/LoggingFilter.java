package com.example.api_gateway.filter;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class LoggingFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        String method = exchange.getRequest().getMethod().name();
        String origin = exchange.getRequest().getHeaders().getFirst(HttpHeaders.ORIGIN);
        
        System.out.println(">>> [API Gateway] Incoming request: " 
                + method + " " + path 
                + " | Origin: " + (origin != null ? origin : "N/A")
                + " | Headers: " + exchange.getRequest().getHeaders().keySet());

        return chain.filter(exchange).then(
                Mono.fromRunnable(() -> {
                    System.out.println("<<< [API Gateway] Outgoing response: " 
                            + exchange.getResponse().getStatusCode()
                            + " for " + method + " " + path);
                })
        );
    }

    @Override
    public int getOrder() {
        return -1;  // higher priority
    }
}