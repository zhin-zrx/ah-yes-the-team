package com.right3.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * JWT 配置，对应 {@code application.yml} 里的 {@code right3.jwt}。
 *
 * @param secret 签名密钥，HMAC-SHA256 要求至少 32 字节
 * @param expire Token 有效期，如 {@code 2h}
 */
@ConfigurationProperties(prefix = "right3.jwt")
public record JwtProperties(String secret, Duration expire) {
}
