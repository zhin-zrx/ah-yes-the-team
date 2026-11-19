package com.right3.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 音瓶回复实体，对应数据库表 {@code t_bottle_reply}。
 * <p>回复者 {@link #replierId} 对外匿名，只在查询时用于关联原瓶投递者。
 */
@TableName("t_bottle_reply")
public class BottleReply {

    /** 主键，数据库自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 被回复的音瓶 id */
    private Long bottleId;

    /** 回复者 id，对应 {@code t_user.id} */
    private Long replierId;

    /** 回复内容 */
    private String content;

    /** 创建时间，由数据库默认值写入 */
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBottleId() {
        return bottleId;
    }

    public void setBottleId(Long bottleId) {
        this.bottleId = bottleId;
    }

    public Long getReplierId() {
        return replierId;
    }

    public void setReplierId(Long replierId) {
        this.replierId = replierId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
