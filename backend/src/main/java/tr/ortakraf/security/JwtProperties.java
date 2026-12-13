package tr.ortakraf.security;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param secret   Base64-encoded HMAC key of at least 256 bits (from .env.local, never committed)
 * @param validity how long a login token is valid
 */
@ConfigurationProperties("ortakraf.jwt")
public record JwtProperties(String secret, Duration validity) {
}
