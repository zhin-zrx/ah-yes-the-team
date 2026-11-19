package com.right3.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 投递音瓶请求体。
 */
public record DropBottleRequest(

        @Size(max = 50, message = "情绪标签不能超过 50 个字符")
        String emotionTag,

        @NotBlank(message = "音瓶内容不能为空")
        @Size(max = 1000, message = "音瓶内容不能超过 1000 个字符")
        String content
) {
}
