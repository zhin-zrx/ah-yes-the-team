package com.right3.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 提交打卡请求体。
 */
public record CheckInRequest(

        @NotBlank(message = "情绪标签不能为空")
        @Size(max = 50, message = "情绪标签不能超过 50 个字符")
        String emotionTag,

        @NotBlank(message = "打卡内容不能为空")
        @Size(max = 500, message = "打卡内容不能超过 500 个字符")
        String content
) {
}
