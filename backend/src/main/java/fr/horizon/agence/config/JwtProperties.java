package fr.horizon.agence.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "horizon.jwt")
public record JwtProperties(String secret, long validiteHeures) {
}
