package com.right3.dto;

import jakarta.validation.constraints.Size;

/**
 * 更新个人资料请求体。
 * <p>字段为 {@code null} 表示不修改；两个字段都不传视为没有需要更新的内容。
 * 头像传空字符串表示清空头像。
 */
public record UpdateProfileRequest(

        @Size(max = 20, message = "昵称不能超过 20 个字符")
        String nickname,

        @Size(max = 255, message = "头像地址不能超过 255 个字符")
        String avatarUrl
) {
}
