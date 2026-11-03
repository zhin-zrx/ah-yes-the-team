package com.right3.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 注册请求体。
 * <p>校验规则只在接口层做，Service 假定入参已经合法。
 * 昵称可以不传，为空时用用户名兜底。
 */
public record RegisterRequest(

        @NotBlank(message = "用户名不能为空")
        @Pattern(regexp = "^[a-zA-Z][a-zA-Z0-9_]{2,19}$",
                message = "用户名需以字母开头，由 3-20 位字母、数字或下划线组成")
        String username,

        @NotBlank(message = "密码不能为空")
        @Size(min = 8, max = 32, message = "密码长度需为 8-32 个字符")
        String password,

        @Size(max = 20, message = "昵称不能超过 20 个字符")
        String nickname
) {
}
