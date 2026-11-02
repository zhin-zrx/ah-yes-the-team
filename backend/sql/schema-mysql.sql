-- Right3 用户表（MySQL 8+）
-- 本地开发默认用 H2，启动时自动执行 resources/db/schema-h2.sql；
-- 需要连 MySQL 时，先手动执行本文件建表，再用 mysql profile 启动。

CREATE TABLE IF NOT EXISTS `t_user` (
    `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username`      VARCHAR(50)     NOT NULL                COMMENT '登录账号，全局唯一',
    `password_hash` VARCHAR(100)    NOT NULL                COMMENT '密码哈希（BCrypt），不存明文',
    `nickname`      VARCHAR(50)     DEFAULT NULL            COMMENT '昵称',
    `avatar_url`    VARCHAR(255)    DEFAULT NULL            COMMENT '头像地址',
    `status`        TINYINT         NOT NULL DEFAULT 1      COMMENT '账号状态：1 正常，0 禁用',
    `created_at`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_username` (`username`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT = '用户表';
