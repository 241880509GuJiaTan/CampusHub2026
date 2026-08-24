-- 用户表
CREATE TABLE IF NOT EXISTS `users` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户ID，主键',
    `account` VARCHAR(50) NOT NULL COMMENT '账号，用于登录，唯一',
    `password` VARCHAR(255) NOT NULL COMMENT '密码，存储加密后的密文',
    `nickname` VARCHAR(50) NOT NULL COMMENT '昵称',
    `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    `college` VARCHAR(100) DEFAULT NULL COMMENT '学院',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系方式',
    `credit_score` INT NOT NULL DEFAULT 100 COMMENT '信用分，初始100',
    `status` VARCHAR(20) NOT NULL DEFAULT 'active' COMMENT '帐号状态：active(正常), disabled(禁用)',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_account` (`account`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';