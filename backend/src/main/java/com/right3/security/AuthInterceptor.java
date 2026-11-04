package com.right3.security;

import com.right3.common.BusinessException;
import com.right3.common.ResultCode;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Token 鉴权拦截器。
 * <p>从 {@code Authorization: Bearer <token>} 取 JWT，校验签名与有效期后把用户 id、
 * 用户名放进 request attribute，后面的 Controller 用 {@code @RequestAttribute} 直接取。
 * <p>失败统一抛 401：不区分「没带 token」「格式不对」「签名错误」「已过期」，
 * 避免给调用方泄露 token 的具体问题。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    /** request attribute：当前登录用户 id（Long） */
    public static final String CURRENT_USER_ID = "right3.currentUserId";
    /** request attribute：当前登录用户名（String），方便记日志 */
    public static final String CURRENT_USERNAME = "right3.currentUsername";

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;

    public AuthInterceptor(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        // 前缀按大小写不敏感比较，兼容 "bearer xxx"
        if (!StringUtils.hasText(header)
                || !header.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
            throw unauthorized();
        }

        String token = header.substring(BEARER_PREFIX.length()).trim();
        if (!StringUtils.hasText(token)) {
            throw unauthorized();
        }

        try {
            Claims claims = jwtService.parse(token);
            request.setAttribute(CURRENT_USER_ID, Long.valueOf(claims.getSubject()));
            request.setAttribute(CURRENT_USERNAME, claims.get("username", String.class));
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            // exp 已过、签名不匹配、token 被篡改、sub 不是数字等，都按未登录处理
            throw unauthorized();
        }
    }

    private BusinessException unauthorized() {
        return new BusinessException(ResultCode.UNAUTHORIZED);
    }
}
