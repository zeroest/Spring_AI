package me.zeroest.spring_ai.ch4.jev;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jev")
public record JevProperties(boolean enabled, String apiKey, String baseUrl, String model) {
}
