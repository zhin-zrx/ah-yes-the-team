package com.right3.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 登录请求体。
 * <p>刻意不套用注册接口的格式规则：账号格式不对也只会得到统一的「用户名或密码错误」，
 * 避免通过 400 的字段提示探测某个用户名是否存在。
 */
public record LoginRequest(

        @NotBlank(message = "用户名不能为空")
        String username,

        @NotBlank(message = "密码不能为空")
        String password
) {
}
