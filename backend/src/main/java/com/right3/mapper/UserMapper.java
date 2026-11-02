package com.right3.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.right3.entity.User;

/**
 * 用户表数据访问层。
 * <p>单表增删改查由 MyBatis-Plus 的 {@link BaseMapper} 直接提供，例如
 * {@code insert}、{@code selectById}、{@code selectOne}、{@code updateById}。
 * 需要多表或复杂条件时，再在这里补自定义方法。
 */
public interface UserMapper extends BaseMapper<User> {
}
