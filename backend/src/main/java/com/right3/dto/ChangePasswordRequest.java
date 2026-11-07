package com.right3.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 修改密码请求体。
 * <p>新密码沿用注册时的长度规则；原密码只校验非空，格式不对由业务层统一提示「原密码不正确」。
 */
public record ChangePasswordRequest(

        @NotBlank(message = "原密码不能为空")
        String oldPassword,

        @NotBlank(message = "新密码不能为空")
        @Size(min = 8, max = 32, message = "密码长度需为 8-32 个字符")
        String newPassword
) {
}
