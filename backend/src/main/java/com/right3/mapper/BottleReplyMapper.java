package com.right3.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.right3.entity.BottleReply;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 音瓶回复数据访问层。
 */
public interface BottleReplyMapper extends BaseMapper<BottleReply> {

    /** 查询我投递的音瓶收到的所有回复，按时间倒序 */
    @Select("SELECT r.* FROM t_bottle_reply r JOIN t_bottle b ON r.bottle_id = b.id "
            + "WHERE b.user_id = #{userId} ORDER BY r.created_at DESC")
    List<BottleReply> selectRepliesForOwner(@Param("userId") Long userId);
}
