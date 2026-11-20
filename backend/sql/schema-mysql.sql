-- Right3 表结构（MySQL 8+）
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

-- 打卡记录：一天一条，由 (user_id, check_date) 唯一索引兜底
CREATE TABLE IF NOT EXISTS `t_check_in` (
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`     BIGINT UNSIGNED NOT NULL                COMMENT '打卡用户 id，对应 t_user.id',
    `emotion_tag` VARCHAR(50)     DEFAULT NULL            COMMENT '情绪标签',
    `content`     VARCHAR(500)    NOT NULL                COMMENT '打卡内容',
    `check_date`  DATE            NOT NULL                COMMENT '打卡日期',
    `created_at`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_checkin_user_date` (`user_id`, `check_date`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT = '打卡记录';

-- 匿名音瓶：投递后进入随机池，捞取后 is_drawn 置 1
CREATE TABLE IF NOT EXISTS `t_bottle` (
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`     BIGINT UNSIGNED NOT NULL                COMMENT '投递者 id，对应 t_user.id',
    `content`     VARCHAR(1000)   NOT NULL                COMMENT '音瓶内容',
    `emotion_tag` VARCHAR(50)     DEFAULT NULL            COMMENT '情绪标签',
    `is_drawn`    TINYINT(1)      NOT NULL DEFAULT 0      COMMENT '是否已被捞取：1 是，0 否',
    `drawn_by`    BIGINT UNSIGNED DEFAULT NULL            COMMENT '捞取者 id，只有捞取者能回复',
    `created_at`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_bottle_draw` (`is_drawn`, `user_id`),
    KEY `idx_bottle_drawn_by` (`drawn_by`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT = '匿名音瓶';

-- 已有数据库升级（CREATE TABLE IF NOT EXISTS 不会补列）：
-- ALTER TABLE `t_bottle`
--   ADD COLUMN `drawn_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '捞取者 id，只有捞取者能回复' AFTER `is_drawn`,
--   ADD KEY `idx_bottle_drawn_by` (`drawn_by`);

-- 音瓶回复：捞到瓶子的用户回复给原投递者
CREATE TABLE IF NOT EXISTS `t_bottle_reply` (
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `bottle_id`   BIGINT UNSIGNED NOT NULL                COMMENT '被回复的音瓶 id',
    `replier_id`  BIGINT UNSIGNED NOT NULL                COMMENT '回复者 id，对应 t_user.id',
    `content`     VARCHAR(500)    NOT NULL                COMMENT '回复内容',
    `created_at`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_reply_bottle` (`bottle_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT = '音瓶回复';
