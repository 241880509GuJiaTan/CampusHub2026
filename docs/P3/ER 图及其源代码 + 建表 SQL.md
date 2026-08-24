# ER 图 + 建表 SQL
## ER图源代码
``` Mermaid
erDiagram
    User {
        String userId PK
        String username
        String phone
        String avatar
        double creditScore
    }

    UserCredentials {
        String userId PK,FK
        String passwordHash
        String salt
        DateTime lastLoginTime
    }

    Student {
        String studentId PK
        String userId FK
        String realName
        String campus
        String department
    }

    DemandCategory {
        String categoryId PK
        String name
        String description
    }

    Location {
        String locationId PK
        double latitude
        double longitude
        String address
        String building
    }

    Demand {
        String demandId PK
        String publisherId FK
        String acceptorId FK
        String categoryId FK
        String locationId FK
        String title
        String description
        BigDecimal reward
        String status
        DateTime publishTime
        DateTime deadline
    }

    Order {
        String orderId PK
        String demandId FK
        String publisherId FK
        String acceptorId FK
        DateTime acceptTime
        DateTime completeTime
        String status
    }

    Evaluation {
        String evalId PK
        String orderId FK
        String fromUserId FK
        String toUserId FK
        int rating
        String comment
        DateTime createTime
    }

    User ||--|| UserCredentials : "has"
    User ||--|| Student : "has"

    User ||--o{ Demand : "publishedBy"
    User ||--o{ Demand : "acceptedBy"
    DemandCategory ||--o{ Demand : "category"
    Location ||--o{ Demand : "location"

    Demand ||--|| Order : "generates"
    User ||--o{ Order : "participantPublisher"
    User ||--o{ Order : "participantAcceptor"

    Order ||--|| Evaluation : "belongsTo"
    User ||--o{ Evaluation : "from"
    User ||--o{ Evaluation : "to"
```
## ER图
![Img](./FILES/ER%20图%20+%20建表%20SQL.md/img-20260615134840.png)
## 建表SQL
-- 数据库字符集设置（支持表情、特殊字符）
CREATE DATABASE IF NOT EXISTS campus_demand DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campus_demand;

-- ====================== 1. 用户表 ======================
CREATE TABLE `user` (
    `user_id`         VARCHAR(36) PRIMARY KEY COMMENT '用户ID（UUID）',
    `username`        VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    `phone`           VARCHAR(20) COMMENT '手机号（可加密存储）',
    `avatar`          VARCHAR(255) COMMENT '头像地址',
    `credit_score`    DECIMAL(5,2) DEFAULT 100.00 COMMENT '信用分',
    `create_time`     DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_phone (phone) COMMENT '手机号索引：用于登录/检索'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户主表';

-- ====================== 2. 用户凭证表（存储敏感信息） ======================
CREATE TABLE `user_credentials` (
    `user_id`         VARCHAR(36) PRIMARY KEY COMMENT '关联用户ID',
    `password_hash`   VARCHAR(255) NOT NULL COMMENT '密码哈希（BCRYPT）',
    `salt`            VARCHAR(64) COMMENT '加密盐（BCRYPT可不用）',
    `last_login_time` DATETIME NULL COMMENT '最后登录时间',
    FOREIGN KEY (user_id) REFERENCES `user`(user_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户敏感凭证表';

-- ====================== 3. 学生信息表 ======================
CREATE TABLE `student` (
    `student_id`      VARCHAR(36) PRIMARY KEY COMMENT '学号/学生ID',
    `user_id`         VARCHAR(36) NOT NULL UNIQUE COMMENT '关联用户ID',
    `real_name`       VARCHAR(50) NOT NULL COMMENT '真实姓名',
    `campus`          VARCHAR(50) COMMENT '校区',
    `department`      VARCHAR(100) COMMENT '院系',
    FOREIGN KEY (user_id) REFERENCES `user`(user_id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生信息表';

-- ====================== 4. 需求分类表 ======================
CREATE TABLE `demand_category` (
    `category_id`     VARCHAR(36) PRIMARY KEY COMMENT '分类ID',
    `name`            VARCHAR(50) NOT NULL COMMENT '分类名称',
    `description`     TEXT COMMENT '分类描述'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='需求分类表';

-- ====================== 5. 位置信息表 ======================
CREATE TABLE `location` (
    `location_id`     INT PRIMARY KEY AUTO_INCREMENT COMMENT '位置ID',
    `latitude`        DECIMAL(10,6) COMMENT '纬度',
    `longitude`       DECIMAL(10,6) COMMENT '经度',
    `address`         VARCHAR(255) COMMENT '详细地址',
    `building`        VARCHAR(100) COMMENT '楼栋'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='位置信息表';

-- ====================== 6. 需求表（核心业务表） ======================
CREATE TABLE `demand` (
    `demand_id`       VARCHAR(36) PRIMARY KEY COMMENT '需求ID',
    `publisher_id`    VARCHAR(36) NOT NULL COMMENT '发布者ID',
    `category_id`     VARCHAR(36) NOT NULL COMMENT '分类ID',
    `location_id`     INT COMMENT '位置ID',
    `title`           VARCHAR(100) NOT NULL COMMENT '标题',
    `description`     TEXT COMMENT '需求描述',
    `reward`          DECIMAL(10,2) COMMENT '悬赏金额',
    `status`          VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING/DOING/DONE/CANCEL',
    `publish_time`    DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    `deadline`        DATETIME COMMENT '截止时间',
    FOREIGN KEY (publisher_id) REFERENCES `user`(user_id),
    FOREIGN KEY (category_id) REFERENCES demand_category(category_id),
    FOREIGN KEY (location_id) REFERENCES location(location_id),
    INDEX idx_publisher (publisher_id),
    INDEX idx_category (category_id),
    INDEX idx_status (status) COMMENT '按状态查询非常频繁'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='需求表';

-- ====================== 7. 订单表 ======================
CREATE TABLE `order` (
    `order_id`        VARCHAR(36) PRIMARY KEY COMMENT '订单ID',
    `demand_id`       VARCHAR(36) NOT NULL UNIQUE COMMENT '需求ID',
    `acceptor_id`     VARCHAR(36) NOT NULL COMMENT '接单者ID',
    `accept_time`     DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '接单时间',
    `complete_time`   DATETIME NULL COMMENT '完成时间',
    `status`          VARCHAR(20) DEFAULT 'RUNNING' COMMENT '订单状态',
    FOREIGN KEY (demand_id) REFERENCES demand(demand_id),
    FOREIGN KEY (acceptor_id) REFERENCES `user`(user_id),
    INDEX idx_demand (demand_id),
    INDEX idx_acceptor (acceptor_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ====================== 8. 评价表 ======================
CREATE TABLE `evaluation` (
    `eval_id`         VARCHAR(36) PRIMARY KEY COMMENT '评价ID',
    `order_id`        VARCHAR(36) NOT NULL UNIQUE COMMENT '订单ID',
    `evaluator_id`    VARCHAR(36) NOT NULL COMMENT '评价人ID',
    `rating`          INT NOT NULL COMMENT '评分 1-5',
    `comment`         TEXT COMMENT '评价内容',
    `create_time`     DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
    FOREIGN KEY (order_id) REFERENCES `order`(order_id),
    FOREIGN KEY (evaluator_id) REFERENCES `user`(user_id),
    INDEX idx_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

-- ====================== 9. 订单参与者表（多对多中间表） ======================
CREATE TABLE `order_participants` (
    `order_id`        VARCHAR(36) NOT NULL COMMENT '订单ID',
    `user_id`         VARCHAR(36) NOT NULL COMMENT '用户ID',
    PRIMARY KEY (order_id, user_id),
    FOREIGN KEY (order_id) REFERENCES `order`(order_id),
    FOREIGN KEY (user_id) REFERENCES `user`(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单-用户多对多中间表';
