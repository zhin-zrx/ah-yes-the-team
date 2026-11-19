package com.right3.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 回复音瓶请求体。
 */
public record ReplyBottleRequest(

        @NotNull(message = "音瓶 id 不能为空")
        Long bottleId,

        @NotBlank(message = "回复内容不能为空")
        @Size(max = 500, message = "回复内容不能超过 500 个字符")
        String content
) {
}
