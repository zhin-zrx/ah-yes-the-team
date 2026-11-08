package com.right3.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 密码加密配置。
 * <p>单独声明成 Bean，登录接口后续也要用同一个 {@link PasswordEncoder} 校验密码，
 * 测试里也能直接注入来断言「库里存的是能匹配明文的哈希」。
 */
@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
