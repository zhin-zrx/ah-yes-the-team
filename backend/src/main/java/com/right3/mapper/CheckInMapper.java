package com.right3.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.right3.entity.CheckIn;

/**
 * 打卡记录数据访问层。
 * <p>单表增删改查由 MyBatis-Plus 的 {@link BaseMapper} 提供；唯一索引防重由数据库兜底。
 */
public interface CheckInMapper extends BaseMapper<CheckIn> {
}
