package com.right3.mapper;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 用户数据访问层测试。
 */
@SpringBootTest
class UserMapperTest {

    @Autowired
    private UserMapper userMapper;

    @Test
    @DisplayName("UserMapper 已被 @MapperScan 扫描并注册为 Bean")
    void mapperIsRegistered() {
        assertThat(userMapper).isNotNull();
    }
}
