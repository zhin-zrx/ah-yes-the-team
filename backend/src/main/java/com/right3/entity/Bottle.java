package com.right3.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 匿名音瓶实体，对应数据库表 {@code t_bottle}。
 * <p>对外（接口返回）永不暴露 {@link #userId}，保证匿名。
 */
@TableName("t_bottle")
public class Bottle {

    /** 主键，数据库自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 投递者 id，对应 {@code t_user.id}，只用于随机匹配时排除自己 */
    private Long userId;

    /** 音瓶内容 */
    private String content;

    /** 情绪标签 */
    private String emotionTag;

    /** 是否已被捞取 */
    private Boolean isDrawn;

    /** 捞取者 id：只有捞到瓶子的人才能回复，防止越权回复任意音瓶 */
    private Long drawnBy;

    /** 创建时间，由数据库默认值写入 */
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getEmotionTag() {
        return emotionTag;
    }

    public void setEmotionTag(String emotionTag) {
        this.emotionTag = emotionTag;
    }

    public Boolean getIsDrawn() {
        return isDrawn;
    }

    public void setIsDrawn(Boolean isDrawn) {
        this.isDrawn = isDrawn;
    }

    public Long getDrawnBy() {
        return drawnBy;
    }

    public void setDrawnBy(Long drawnBy) {
        this.drawnBy = drawnBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
