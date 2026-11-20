package com.right3.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.right3.entity.Bottle;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 音瓶数据访问层。
 * <p>捞瓶的并发安全通过「随机查询候选瓶 + 条件原子更新」两步配合实现，避免并发重复捞到同一瓶。
 */
public interface BottleMapper extends BaseMapper<Bottle> {

    /** 随机取一条未被捞取、且不是自己投递的音瓶（只查询，不修改状态） */
    @Select("SELECT * FROM t_bottle WHERE user_id != #{userId} AND is_drawn = false ORDER BY RAND() LIMIT 1")
    Bottle selectRandomUndrawn(@Param("userId") Long userId);

    /** 原子抢占：仅当该瓶仍是未捞状态时标记为已捞，并记录捞取者，返回受影响行数（1 = 抢占成功） */
    @Update("UPDATE t_bottle SET is_drawn = true, drawn_by = #{drawnBy} WHERE id = #{id} AND is_drawn = false")
    int markDrawnIfUndrawn(@Param("id") Long id, @Param("drawnBy") Long drawnBy);
}
