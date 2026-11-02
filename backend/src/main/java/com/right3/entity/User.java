package com.right3.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 用户实体，对应数据库表 {@code t_user}。
 * <p>表名没有直接用 {@code user}：它是 SQL 保留字，在 H2 等数据库里需要额外转义，统一用 {@code t_user} 更省事。
 * <p>密码只存 BCrypt 哈希，任何情况下都不保存明文，也不把 {@link #passwordHash} 返回给前端。
 */
@TableName("t_user")
public class User {

    /** 账号状态：正常 */
    public static final int STATUS_ENABLED = 1;
    /** 账号状态：禁用 */
    public static final int STATUS_DISABLED = 0;

    /** 主键，数据库自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 登录账号，全局唯一 */
    private String username;

    /** 密码哈希（BCrypt），不存明文 */
    private String passwordHash;

    /** 昵称，未设置时可由前端回退展示 username */
    private String nickname;

    /** 头像地址 */
    private String avatarUrl;

    /** 账号状态，见 {@link #STATUS_ENABLED} / {@link #STATUS_DISABLED} */
    private Integer status;

    /** 创建时间，由数据库默认值写入 */
    private LocalDateTime createdAt;

    /** 更新时间，由数据库默认值写入 */
    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
