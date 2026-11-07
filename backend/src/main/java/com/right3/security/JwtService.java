package com.right3.security;

import com.right3.config.JwtProperties;
import com.right3.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

/**
 * JWT 签发与解析。
 * <p>只负责「生成 token」和「校验并取回声明」，不关心 HTTP 细节：
 * 登录接口调用 {@link #issue(User)}，后续鉴权拦截器调用 {@link #parse(String)}。
 */
@Component
public class JwtService {

    private final SecretKey key;
    private final Duration expire;

    public JwtService(JwtProperties properties) {
        // 密钥不足 32 字节时这里会直接抛 WeakKeyException，让应用启动失败，而不是发出可被爆破的 token
        this.key = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
        this.expire = properties.expire();
    }

    /** 为已登录用户签发 token：subject 存用户 id，附带 username 方便日志排查 */
    public String issue(User user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim("username", user.getUsername())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(expire)))
                .signWith(key)
                .compact();
    }

    /** 有效期换算成秒，直接返回给前端 */
    public long expiresInSeconds() {
        return expire.toSeconds();
    }

    /**
     * 校验签名与有效期并取回声明。
     *
     * @throws io.jsonwebtoken.JwtException token 非法、被篡改或已过期
     */
    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
