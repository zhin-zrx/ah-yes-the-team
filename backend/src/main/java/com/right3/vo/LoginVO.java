package com.right3.vo;

/**
 * 登录成功返回：token 与当前用户信息。
 *
 * @param token     访问令牌，后续请求放在 Authorization 请求头
 * @param tokenType 固定为 {@code Bearer}，前端拼成 {@code Authorization: Bearer <token>}
 * @param expiresIn 有效期（秒）
 * @param user      登录用户信息，不含密码
 */
public record LoginVO(String token, String tokenType, long expiresIn, UserVO user) {

    public static final String BEARER = "Bearer";

    public static LoginVO of(String token, long expiresIn, UserVO user) {
        return new LoginVO(token, BEARER, expiresIn, user);
    }
}
