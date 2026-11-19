package com.right3.vo;

import com.right3.entity.Bottle;

import java.time.LocalDateTime;

/**
 * 匿名音瓶返回对象：只暴露 id / content / emotionTag / createdAt，不暴露投递者 userId。
 */
public record BottleVO(Long id, String content, String emotionTag, LocalDateTime createdAt) {

    public static BottleVO from(Bottle b) {
        return new BottleVO(b.getId(), b.getContent(), b.getEmotionTag(), b.getCreatedAt());
    }
}
