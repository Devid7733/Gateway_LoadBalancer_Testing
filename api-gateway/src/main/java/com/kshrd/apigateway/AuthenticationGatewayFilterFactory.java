package com.kshrd.apigateway;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class AuthenticationGatewayFilterFactory
        extends AbstractGatewayFilterFactory<AuthenticationGatewayFilterFactory.Config> {

    public AuthenticationGatewayFilterFactory() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            // Check if route requires an auth header
            if (config.isRequired()) {
                if (!exchange.getRequest().getHeaders().containsKey("Authorization")) {
                    // Reject request immediately with 401 Unauthorized
                    exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                    return exchange.getResponse().setComplete();
                }
            }
            // If valid or not required, forward to downstream
            return chain.filter(exchange);
        };
    }

    // Config class to bind parameters from application.yml
    public static class Config {
        private boolean required = true;

        public boolean isRequired() { return required; }
        public void setRequired(boolean required) { this.required = required; }
    }
}
