CREATE TABLE IF NOT EXISTS `message` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `from_user_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '发送者ID（系统消息为NULL）',
    `to_user_id` BIGINT UNSIGNED NOT NULL COMMENT '接收者ID',
    `type` VARCHAR(20) NOT NULL COMMENT '消息类型：system(系统), private(私聊)',
    `title` VARCHAR(100) NOT NULL COMMENT '消息标题',
    `content` VARCHAR(500) NOT NULL COMMENT '消息内容',
    `related_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '关联业务ID（如订单ID）',
    `is_read` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已读',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    INDEX `idx_to_user` (`to_user_id`),
    INDEX `idx_from_user` (`from_user_id`),
    INDEX `idx_read` (`is_read`),
    FOREIGN KEY (`to_user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`from_user_id`) REFERENCES `users`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息通知表';