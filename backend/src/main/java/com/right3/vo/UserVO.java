package com.right3.vo;

import com.right3.entity.User;

import java.time.LocalDateTime;

/**
 * 返回给前端的用户信息。
 * <p>刻意不包含 {@code passwordHash}：密码哈希永远不离开服务端。
 */
public record UserVO(
        Long id,
        String username,
        String nickname,
        String avatarUrl,
        Integer status,
        LocalDateTime createdAt
) {

    public static UserVO from(User user) {
        return new UserVO(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getAvatarUrl(),
                user.getStatus(),
                user.getCreatedAt());
    }
}
