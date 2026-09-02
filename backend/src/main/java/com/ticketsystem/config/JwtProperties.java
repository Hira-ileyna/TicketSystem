package com.ticketsystem.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * EN: Strongly-typed binding for the "app.jwt.*" properties in application.yml.
 * TR: application.yml içindeki "app.jwt.*" ayarlarının tip güvenli (strongly-typed) bağlaması.
 */
@Component
@ConfigurationProperties(prefix = "app.jwt")
@Getter
@Setter
public class JwtProperties {
    private String secret;
    private long expirationMs;
}
