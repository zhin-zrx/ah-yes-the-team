package com.right3.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 启用 {@link JwtProperties} 的配置绑定。
 * <p>record 是不可变的，只能走构造器绑定，所以需要 {@code @EnableConfigurationProperties} 显式注册。
 */
@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class JwtConfig {
}
