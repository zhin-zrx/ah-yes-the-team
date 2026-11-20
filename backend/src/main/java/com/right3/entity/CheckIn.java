package com.right3.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDate;

/**
 * 打卡记录实体，对应数据库表 {@code t_check_in}。
 * <p>一天一条：{@code (user_id, check_date)} 唯一索引兜底，接口层先友好查重。
 */
@TableName("t_check_in")
public class CheckIn {

    /** 主键，数据库自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 打卡用户 id，对应 {@code t_user.id} */
    private Long userId;

    /** 情绪标签 */
    private String emotionTag;

    /** 打卡内容 */
    private String content;

    /** 打卡日期（当天） */
    private LocalDate checkDate;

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

    public String getEmotionTag() {
        return emotionTag;
    }

    public void setEmotionTag(String emotionTag) {
        this.emotionTag = emotionTag;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDate getCheckDate() {
        return checkDate;
    }

    public void setCheckDate(LocalDate checkDate) {
        this.checkDate = checkDate;
    }
}
