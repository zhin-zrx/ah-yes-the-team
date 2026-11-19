package com.right3.vo;

import com.right3.entity.CheckIn;

import java.time.LocalDate;

/**
 * 打卡记录返回对象，字段用 camelCase，便于前端直接读取。
 */
public record CheckInVO(Long id, String emotionTag, String content, LocalDate checkDate) {

    public static CheckInVO from(CheckIn c) {
        return new CheckInVO(c.getId(), c.getEmotionTag(), c.getContent(), c.getCheckDate());
    }
}
