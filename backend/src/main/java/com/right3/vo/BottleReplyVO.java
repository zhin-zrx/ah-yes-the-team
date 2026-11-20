package com.right3.vo;

import com.right3.entity.BottleReply;

import java.time.LocalDateTime;

/**
 * 音瓶回复返回对象：匿名，不暴露回复者 userId。
 */
public record BottleReplyVO(Long bottleId, String content, LocalDateTime createdAt) {

    public static BottleReplyVO from(BottleReply r) {
        return new BottleReplyVO(r.getBottleId(), r.getContent(), r.getCreatedAt());
    }
}
