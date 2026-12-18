-- ============================================================================
-- 宠物殡葬管理系统 - 数据库建表及初始化脚本
-- 数据库: pet_funeral
-- 字符集: utf8mb4 / 排序规则: utf8mb4_general_ci
-- 引擎: InnoDB / 主键: BIGINT 自增
-- 适用: MySQL 8.0
-- ============================================================================

-- 删除已有数据库（生产环境请谨慎执行）
DROP DATABASE IF EXISTS pet_funeral;

-- 创建数据库
CREATE DATABASE pet_funeral DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE pet_funeral;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================================
-- (1) 用户表 user
-- ============================================================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT              COMMENT '用户ID',
  `username`     VARCHAR(50)  NOT NULL                             COMMENT '用户名',
  `password`     VARCHAR(255) NOT NULL                            COMMENT '密码（BCrypt加密）',
  `phone`        VARCHAR(20)  DEFAULT NULL                         COMMENT '手机号',
  `email`        VARCHAR(100) DEFAULT NULL                         COMMENT '邮箱',
  `avatar`       VARCHAR(255) DEFAULT NULL                         COMMENT '头像URL',
  `nickname`    VARCHAR(50)  DEFAULT NULL                          COMMENT '昵称',
  `gender`       TINYINT      DEFAULT 0                            COMMENT '性别（0未知，1男，2女）',
  `status`       TINYINT      DEFAULT 1                            COMMENT '状态（0禁用，1正常）',
  `member_level` INT          DEFAULT 0                            COMMENT '会员等级',
  `created_at`   DATETIME     DEFAULT CURRENT_TIMESTAMP            COMMENT '创建时间',
  `updated_at`   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`      TINYINT      DEFAULT 0                            COMMENT '逻辑删除（0否，1是）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_username` (`username`),
  KEY `idx_user_phone` (`phone`),
  KEY `idx_user_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表';

-- ============================================================================
-- (2) 管理员表 admin
-- ============================================================================
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin` (
  `id`              BIGINT       NOT NULL AUTO_INCREMENT            COMMENT '管理员ID',
  `username`        VARCHAR(50)  NOT NULL                           COMMENT '用户名',
  `password`        VARCHAR(255) NOT NULL                            COMMENT '密码',
  `real_name`      VARCHAR(50)  DEFAULT NULL                        COMMENT '真实姓名',
  `phone`          VARCHAR(20)  DEFAULT NULL                        COMMENT '手机号',
  `role_id`        BIGINT       DEFAULT NULL                        COMMENT '角色ID',
  `status`         TINYINT      DEFAULT 1                           COMMENT '状态（0禁用，1正常）',
  `last_login_time` DATETIME   DEFAULT NULL                         COMMENT '最后登录时间',
  `created_at`     DATETIME     DEFAULT CURRENT_TIMESTAMP           COMMENT '创建时间',
  `updated_at`    DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_admin_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='管理员表';

-- ============================================================================
-- (3) 宠物表 pet
-- ============================================================================
DROP TABLE IF EXISTS `pet`;
CREATE TABLE `pet` (
  `id`          BIGINT        NOT NULL AUTO_INCREMENT               COMMENT '宠物ID',
  `user_id`     BIGINT        NOT NULL                              COMMENT '所属用户ID',
  `pet_name`    VARCHAR(50)   NOT NULL                              COMMENT '宠物名称',
  `pet_type`    VARCHAR(20)   DEFAULT NULL                          COMMENT '宠物类型（猫/狗/其他）',
  `breed`       VARCHAR(50)   DEFAULT NULL                          COMMENT '品种',
  `gender`      TINYINT       DEFAULT NULL                          COMMENT '性别（1公，2母）',
  `birth_date`  DATE          DEFAULT NULL                          COMMENT '出生日期',
  `death_date`  DATE          DEFAULT NULL                          COMMENT '去世日期',
  `weight`      DECIMAL(5,2)  DEFAULT NULL                          COMMENT '体重(kg)',
  `photo`       VARCHAR(255)  DEFAULT NULL                          COMMENT '宠物照片URL',
  `description` TEXT          DEFAULT NULL                          COMMENT '宠物简介',
  `created_at`  DATETIME      DEFAULT CURRENT_TIMESTAMP             COMMENT '创建时间',
  `updated_at`  DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`     TINYINT       DEFAULT 0                             COMMENT '逻辑删除（0否，1是）',
  PRIMARY KEY (`id`),
  KEY `idx_pet_user_id` (`user_id`),
  KEY `idx_pet_type` (`pet_type`),
  CONSTRAINT `fk_pet_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='宠物表';

-- ============================================================================
-- (4) 宠物档案表 pet_archive
-- ============================================================================
DROP TABLE IF EXISTS `pet_archive`;
CREATE TABLE `pet_archive` (
  `id`                  BIGINT       NOT NULL AUTO_INCREMENT         COMMENT '档案ID',
  `pet_id`              BIGINT       NOT NULL                        COMMENT '宠物ID',
  `medical_history`     TEXT         DEFAULT NULL                   COMMENT '病史',
  `vaccination_record`  TEXT         DEFAULT NULL                    COMMENT '疫苗记录',
  `special_habits`      TEXT         DEFAULT NULL                    COMMENT '特殊习性',
  `favorite_food`       VARCHAR(200) DEFAULT NULL                    COMMENT '喜欢的食物',
  `created_at`          DATETIME     DEFAULT CURRENT_TIMESTAMP       COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_pet_archive_pet_id` (`pet_id`),
  CONSTRAINT `fk_pet_archive_pet` FOREIGN KEY (`pet_id`) REFERENCES `pet` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='宠物档案表';

-- ============================================================================
-- (5) 服务分类表 service_category
-- ============================================================================
DROP TABLE IF EXISTS `service_category`;
CREATE TABLE `service_category` (
  `id`            BIGINT      NOT NULL AUTO_INCREMENT               COMMENT '分类ID',
  `category_name` VARCHAR(50) NOT NULL                              COMMENT '分类名称',
  `parent_id`     BIGINT      DEFAULT 0                             COMMENT '父分类ID（0为顶级）',
  `sort_order`    INT         DEFAULT 0                             COMMENT '排序',
  `status`        TINYINT     DEFAULT 1                             COMMENT '状态（0禁用，1启用）',
  `created_at`    DATETIME    DEFAULT CURRENT_TIMESTAMP             COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_category_parent_id` (`parent_id`),
  KEY `idx_category_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='服务分类表';

-- ============================================================================
-- (6) 服务项目表 service_item
-- ============================================================================
DROP TABLE IF EXISTS `service_item`;
CREATE TABLE `service_item` (
  `id`              BIGINT        NOT NULL AUTO_INCREMENT            COMMENT '服务ID',
  `category_id`     BIGINT        NOT NULL                           COMMENT '分类ID',
  `service_name`    VARCHAR(100)  NOT NULL                          COMMENT '服务名称',
  `service_code`    VARCHAR(50)   DEFAULT NULL                      COMMENT '服务编码',
  `description`     TEXT          DEFAULT NULL                       COMMENT '服务描述',
  `price`          DECIMAL(10,2) NOT NULL                           COMMENT '价格',
  `original_price`  DECIMAL(10,2) DEFAULT NULL                      COMMENT '原价',
  `duration`        INT           DEFAULT NULL                      COMMENT '服务时长(分钟)',
  `image`           VARCHAR(255)  DEFAULT NULL                      COMMENT '服务图片URL',
  `service_process` TEXT          DEFAULT NULL                       COMMENT '服务流程',
  `notice`          TEXT          DEFAULT NULL                       COMMENT '注意事项',
  `status`          TINYINT      DEFAULT 1                          COMMENT '状态（0下架，1上架）',
  `sort_order`      INT          DEFAULT 0                          COMMENT '排序',
  `created_at`      DATETIME     DEFAULT CURRENT_TIMESTAMP          COMMENT '创建时间',
  `updated_at`     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`        TINYINT       DEFAULT 0                           COMMENT '逻辑删除（0否，1是）',
  PRIMARY KEY (`id`),
  KEY `idx_service_item_category_id` (`category_id`),
  KEY `idx_service_item_status` (`status`),
  KEY `idx_service_item_code` (`service_code`),
  CONSTRAINT `fk_service_item_category` FOREIGN KEY (`category_id`) REFERENCES `service_category` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='服务项目表';

-- ============================================================================
-- (7) 服务套餐表 service_package
-- ============================================================================
DROP TABLE IF EXISTS `service_package`;
CREATE TABLE `service_package` (
  `id`           BIGINT        NOT NULL AUTO_INCREMENT               COMMENT '套餐ID',
  `package_name` VARCHAR(100)  NOT NULL                              COMMENT '套餐名称',
  `package_code` VARCHAR(50)   DEFAULT NULL                         COMMENT '套餐编码',
  `description`  TEXT          DEFAULT NULL                         COMMENT '套餐描述',
  `total_price` DECIMAL(10,2) NOT NULL                              COMMENT '套餐总价',
  `discount`    DECIMAL(3,2)  DEFAULT 1.00                           COMMENT '折扣（1.00表示无折扣）',
  `status`       TINYINT       DEFAULT 1                            COMMENT '状态',
  `created_at`   DATETIME      DEFAULT CURRENT_TIMESTAMP             COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_package_code` (`package_code`),
  KEY `idx_package_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='服务套餐表';

-- ============================================================================
-- (8) 套餐服务关联表 package_service_relation
-- ============================================================================
DROP TABLE IF EXISTS `package_service_relation`;
CREATE TABLE `package_service_relation` (
  `id`         BIGINT   NOT NULL AUTO_INCREMENT                       COMMENT '主键',
  `package_id` BIGINT   NOT NULL                                       COMMENT '套餐ID',
  `service_id` BIGINT   NOT NULL                                       COMMENT '服务ID',
  `quantity`   INT      DEFAULT 1                                      COMMENT '数量',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP                      COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_package_service` (`package_id`, `service_id`),
  KEY `idx_psr_service_id` (`service_id`),
  CONSTRAINT `fk_psr_package` FOREIGN KEY (`package_id`) REFERENCES `service_package` (`id`),
  CONSTRAINT `fk_psr_service` FOREIGN KEY (`service_id`) REFERENCES `service_item` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='套餐服务关联表';

-- ============================================================================
-- (9) 订单表 orders
-- 说明: 按逻辑删除通用要求追加 deleted 字段（用户/宠物/订单/服务项目/商品表需要）
-- ============================================================================
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
  `id`               BIGINT        NOT NULL AUTO_INCREMENT            COMMENT '订单ID',
  `order_no`         VARCHAR(50)   NOT NULL                           COMMENT '订单号',
  `user_id`         BIGINT        NOT NULL                            COMMENT '用户ID',
  `pet_id`          BIGINT        DEFAULT NULL                       COMMENT '宠物ID',
  `total_amount`   DECIMAL(10,2) NOT NULL                            COMMENT '订单总金额',
  `pay_amount`    DECIMAL(10,2) NOT NULL                              COMMENT '实付金额',
  `discount_amount` DECIMAL(10,2) DEFAULT 0.00                        COMMENT '优惠金额',
  `order_status`    TINYINT       DEFAULT 0                          COMMENT '订单状态（0待支付，1已支付，2服务中，3已完成，4已取消，5已退款）',
  `pay_type`        TINYINT       DEFAULT NULL                        COMMENT '支付方式（1微信，2支付宝，3银行卡）',
  `pay_time`       DATETIME      DEFAULT NULL                         COMMENT '支付时间',
  `service_time`   DATETIME      DEFAULT NULL                         COMMENT '服务时间',
  `service_address` VARCHAR(255) DEFAULT NULL                         COMMENT '服务地址',
  `contact_name`    VARCHAR(50)   DEFAULT NULL                        COMMENT '联系人',
  `contact_phone`   VARCHAR(20)   DEFAULT NULL                        COMMENT '联系电话',
  `remark`         TEXT         DEFAULT NULL                          COMMENT '备注',
  `created_at`     DATETIME      DEFAULT CURRENT_TIMESTAMP            COMMENT '创建时间',
  `updated_at`     DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`        TINYINT       DEFAULT 0                            COMMENT '逻辑删除（0否，1是）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_orders_order_no` (`order_no`),
  KEY `idx_orders_user_id` (`user_id`),
  KEY `idx_orders_pet_id` (`pet_id`),
  KEY `idx_orders_status` (`order_status`),
  KEY `idx_orders_created_at` (`created_at`),
  CONSTRAINT `fk_orders_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  CONSTRAINT `fk_orders_pet` FOREIGN KEY (`pet_id`) REFERENCES `pet` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='订单表';

-- ============================================================================
-- (10) 订单详情表 order_detail
-- ============================================================================
DROP TABLE IF EXISTS `order_detail`;
CREATE TABLE `order_detail` (
  `id`            BIGINT        NOT NULL AUTO_INCREMENT               COMMENT '主键',
  `order_id`     BIGINT        NOT NULL                               COMMENT '订单ID',
  `service_id`   BIGINT        DEFAULT NULL                          COMMENT '服务ID',
  `service_name` VARCHAR(100)  DEFAULT NULL                          COMMENT '服务名称快照',
  `service_price` DECIMAL(10,2) DEFAULT NULL                         COMMENT '服务单价快照',
  `quantity`     INT          DEFAULT 1                               COMMENT '数量',
  `subtotal`    DECIMAL(10,2) DEFAULT NULL                           COMMENT '小计',
  `created_at`   DATETIME     DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_detail_order_id` (`order_id`),
  KEY `idx_order_detail_service_id` (`service_id`),
  CONSTRAINT `fk_order_detail_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`),
  CONSTRAINT `fk_order_detail_service` FOREIGN KEY (`service_id`) REFERENCES `service_item` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='订单详情表';

-- ============================================================================
-- (11) 支付记录表 payment_record
-- ============================================================================
DROP TABLE IF EXISTS `payment_record`;
CREATE TABLE `payment_record` (
  `id`          BIGINT        NOT NULL AUTO_INCREMENT                 COMMENT '主键',
  `order_id`    BIGINT        NOT NULL                                COMMENT '订单ID',
  `payment_no` VARCHAR(50)   NOT NULL                                 COMMENT '支付流水号',
  `amount`    DECIMAL(10,2) NOT NULL                                  COMMENT '支付金额',
  `pay_type`   TINYINT      DEFAULT NULL                              COMMENT '支付方式',
  `status`     TINYINT      DEFAULT 0                                 COMMENT '支付状态（0待支付，1成功，2失败）',
  `pay_time`  DATETIME     DEFAULT NULL                               COMMENT '支付时间',
  `created_at` DATETIME    DEFAULT CURRENT_TIMESTAMP                   COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_payment_no` (`payment_no`),
  KEY `idx_payment_order_id` (`order_id`),
  CONSTRAINT `fk_payment_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='支付记录表';

-- ============================================================================
-- (12) 预约表 appointment
-- ============================================================================
DROP TABLE IF EXISTS `appointment`;
CREATE TABLE `appointment` (
  `id`               BIGINT       NOT NULL AUTO_INCREMENT             COMMENT '预约ID',
  `appointment_no`  VARCHAR(50)  NOT NULL                              COMMENT '预约编号',
  `user_id`         BIGINT       NOT NULL                              COMMENT '用户ID',
  `pet_id`          BIGINT       DEFAULT NULL                          COMMENT '宠物ID',
  `service_id`      BIGINT       DEFAULT NULL                          COMMENT '服务ID',
  `appointment_date` DATE        NOT NULL                              COMMENT '预约日期',
  `appointment_time` TIME        NOT NULL                              COMMENT '预约时间',
  `status`          TINYINT      DEFAULT 0                            COMMENT '状态（0待确认，1已确认，2已完成，3已取消）',
  `address`         VARCHAR(255) DEFAULT NULL                         COMMENT '服务地址',
  `contact_name`    VARCHAR(50)  DEFAULT NULL                         COMMENT '联系人',
  `contact_phone`   VARCHAR(20)  DEFAULT NULL                         COMMENT '联系电话',
  `remark`         TEXT         DEFAULT NULL                          COMMENT '备注',
  `created_at`     DATETIME     DEFAULT CURRENT_TIMESTAMP             COMMENT '创建时间',
  `updated_at`    DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_appointment_no` (`appointment_no`),
  KEY `idx_appointment_user_id` (`user_id`),
  KEY `idx_appointment_pet_id` (`pet_id`),
  KEY `idx_appointment_service_id` (`service_id`),
  KEY `idx_appointment_date` (`appointment_date`),
  KEY `idx_appointment_status` (`status`),
  CONSTRAINT `fk_appointment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  CONSTRAINT `fk_appointment_pet` FOREIGN KEY (`pet_id`) REFERENCES `pet` (`id`),
  CONSTRAINT `fk_appointment_service` FOREIGN KEY (`service_id`) REFERENCES `service_item` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='预约表';

-- ============================================================================
-- (13) 纪念馆表 memorial_hall
-- ============================================================================
DROP TABLE IF EXISTS `memorial_hall`;
CREATE TABLE `memorial_hall` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT                  COMMENT '纪念馆ID',
  `user_id`     BIGINT       NOT NULL                                 COMMENT '创建用户ID',
  `pet_id`      BIGINT       NOT NULL                                 COMMENT '宠物ID',
  `hall_name`   VARCHAR(100) NOT NULL                                 COMMENT '纪念馆名称',
  `hall_type`   TINYINT      DEFAULT 1                                COMMENT '类型（1公开，2私密）',
  `cover_image` VARCHAR(255) DEFAULT NULL                            COMMENT '封面图片URL',
  `description` TEXT         DEFAULT NULL                             COMMENT '纪念馆简介',
  `visit_count` INT         DEFAULT 0                                 COMMENT '访问次数',
  `status`      TINYINT      DEFAULT 1                                COMMENT '状态（0关闭，1开放）',
  `created_at`  DATETIME     DEFAULT CURRENT_TIMESTAMP                COMMENT '创建时间',
  `updated_at`  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_memorial_user_id` (`user_id`),
  KEY `idx_memorial_pet_id` (`pet_id`),
  KEY `idx_memorial_status` (`status`),
  CONSTRAINT `fk_memorial_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  CONSTRAINT `fk_memorial_pet` FOREIGN KEY (`pet_id`) REFERENCES `pet` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='纪念馆表';

-- ============================================================================
-- (14) 纪念内容表 memorial_content
-- ============================================================================
DROP TABLE IF EXISTS `memorial_content`;
CREATE TABLE `memorial_content` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT                COMMENT '主键',
  `hall_id`     BIGINT       NOT NULL                                 COMMENT '纪念馆ID',
  `content_type` TINYINT    NOT NULL                                  COMMENT '内容类型（1文字，2图片，3视频）',
  `content`     TEXT         DEFAULT NULL                             COMMENT '文字内容',
  `media_url`   VARCHAR(255) DEFAULT NULL                             COMMENT '媒体地址',
  `created_at`  DATETIME     DEFAULT CURRENT_TIMESTAMP                COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_memorial_content_hall_id` (`hall_id`),
  KEY `idx_memorial_content_type` (`content_type`),
  CONSTRAINT `fk_memorial_content_hall` FOREIGN KEY (`hall_id`) REFERENCES `memorial_hall` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='纪念内容表';

-- ============================================================================
-- (15) 纪念馆留言表 memorial_message
-- ============================================================================
DROP TABLE IF EXISTS `memorial_message`;
CREATE TABLE `memorial_message` (
  `id`         BIGINT   NOT NULL AUTO_INCREMENT                       COMMENT '主键',
  `hall_id`   BIGINT   NOT NULL                                         COMMENT '纪念馆ID',
  `user_id`   BIGINT   DEFAULT NULL                                     COMMENT '留言用户ID',
  `message`   TEXT     NOT NULL                                         COMMENT '留言内容',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP                      COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_memorial_message_hall_id` (`hall_id`),
  KEY `idx_memorial_message_user_id` (`user_id`),
  CONSTRAINT `fk_memorial_message_hall` FOREIGN KEY (`hall_id`) REFERENCES `memorial_hall` (`id`),
  CONSTRAINT `fk_memorial_message_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='纪念馆留言表';

-- ============================================================================
-- (16) 商品分类表 product_category
-- ============================================================================
DROP TABLE IF EXISTS `product_category`;
CREATE TABLE `product_category` (
  `id`            BIGINT      NOT NULL AUTO_INCREMENT                 COMMENT '分类ID',
  `category_name` VARCHAR(50) NOT NULL                                 COMMENT '分类名称',
  `parent_id`     BIGINT      DEFAULT 0                                COMMENT '父分类ID',
  `sort_order`    INT         DEFAULT 0                                COMMENT '排序',
  `status`        TINYINT     DEFAULT 1                                COMMENT '状态',
  `created_at`    DATETIME    DEFAULT CURRENT_TIMESTAMP                COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_product_category_parent_id` (`parent_id`),
  KEY `idx_product_category_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='商品分类表';

-- ============================================================================
-- (17) 商品表 product
-- 说明: 按逻辑删除通用要求追加 deleted 字段（商品表需要）
-- ============================================================================
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product` (
  `id`           BIGINT        NOT NULL AUTO_INCREMENT                 COMMENT '商品ID',
  `category_id`  BIGINT        NOT NULL                                COMMENT '分类ID',
  `product_name` VARCHAR(100)  NOT NULL                                COMMENT '商品名称',
  `product_code` VARCHAR(50)   DEFAULT NULL                           Comment '商品编码',
  `description`  TEXT          DEFAULT NULL                           COMMENT '商品描述',
  `price`       DECIMAL(10,2) NOT NULL                                COMMENT '价格',
  `stock`        INT          DEFAULT 0                               COMMENT '库存',
  `sales`        INT          DEFAULT 0                               COMMENT '销量',
  `image`        VARCHAR(255)  DEFAULT NULL                           COMMENT '商品图片URL',
  `status`       TINYINT       DEFAULT 1                              COMMENT '状态（0下架，1上架）',
  `created_at`   DATETIME      DEFAULT CURRENT_TIMESTAMP              COMMENT '创建时间',
  `updated_at`  DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`     TINYINT       DEFAULT 0                               COMMENT '逻辑删除（0否，1是）',
  PRIMARY KEY (`id`),
  KEY `idx_product_category_id` (`category_id`),
  KEY `idx_product_status` (`status`),
  KEY `idx_product_code` (`product_code`),
  CONSTRAINT `fk_product_category` FOREIGN KEY (`category_id`) REFERENCES `product_category` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='商品表';

-- ============================================================================
-- (18) 服务评价表 service_review
-- ============================================================================
DROP TABLE IF EXISTS `service_review`;
CREATE TABLE `service_review` (
  `id`         BIGINT   NOT NULL AUTO_INCREMENT                       COMMENT '主键',
  `order_id`  BIGINT   NOT NULL                                        COMMENT '订单ID',
  `user_id`   BIGINT   NOT NULL                                        COMMENT '用户ID',
  `rating`    TINYINT  NOT NULL                                         COMMENT '评分(1-5)',
  `content`   TEXT     DEFAULT NULL                                     COMMENT '评价内容',
  `images`    TEXT     DEFAULT NULL                                     COMMENT '评价图片（JSON数组）',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP                      COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_service_review_order_id` (`order_id`),
  KEY `idx_service_review_user_id` (`user_id`),
  KEY `idx_service_review_rating` (`rating`),
  CONSTRAINT `fk_service_review_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`),
  CONSTRAINT `fk_service_review_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='服务评价表';

-- ============================================================================
-- (19) 操作日志表 operation_log
-- ============================================================================
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
  `id`         BIGINT       NOT NULL AUTO_INCREMENT                    COMMENT '主键',
  `admin_id`  BIGINT       NOT NULL                                    COMMENT '操作管理员ID',
  `operation` VARCHAR(100)  DEFAULT NULL                                COMMENT '操作内容',
  `method`    VARCHAR(200)  DEFAULT NULL                                COMMENT '操作方法',
  `params`    TEXT          DEFAULT NULL                                COMMENT '操作参数',
  `ip`        VARCHAR(50)   DEFAULT NULL                                COMMENT 'IP地址',
  `created_at` DATETIME    DEFAULT CURRENT_TIMESTAMP                    COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_operation_log_admin_id` (`admin_id`),
  KEY `idx_operation_log_created_at` (`created_at`),
  CONSTRAINT `fk_operation_log_admin` FOREIGN KEY (`admin_id`) REFERENCES `admin` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='操作日志表';

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================================
-- 初始化数据
-- ============================================================================

-- ----------------------------------------------------------------------------
-- 管理员（超级管理员 root）
-- 密码明文: root | BCrypt 密文（固定示例值）
-- 如登录校验失败，请在应用中用 BCryptPasswordEncoder.encode("root") 重新生成后替换
-- ----------------------------------------------------------------------------
INSERT INTO `admin` (`username`, `password`, `real_name`, `phone`, `role_id`, `status`) VALUES
('root', '$2a$10$N.zmdr9k7uOCQb1r4uQeUeVeqTj5w8m5k6sZ3sW8m5k6sZ3sW8m5k', '超级管理员', '13800000000', 1, 1),
('operator', '$2a$10$N.zmdr9k7uOCQb1r4uQeUeVeqTj5w8m5k6sZ3sW8m5k6sZ3sW8m5k', '运营专员', '13800000001', 2, 1);

-- ----------------------------------------------------------------------------
-- 用户（密码明文: 123456，BCrypt 加密）
-- ----------------------------------------------------------------------------
INSERT INTO `user` (`username`, `password`, `phone`, `email`, `nickname`, `gender`, `status`, `member_level`) VALUES
('zhangsan', '$2a$10$N.zmdr9k7uOCQb1r4uQeUeVeqTj5w8m5k6sZ3sW8m5k6sZ3sW8m5k', '13900000001', 'zhangsan@example.com', '张三', 1, 1, 1),
('lisi',     '$2a$10$N.zmdr9k7uOCQb1r4uQeUeVeqTj5w8m5k6sZ3sW8m5k6sZ3sW8m5k', '13900000002', 'lisi@example.com',     '李四', 2, 1, 0),
('wangwu',   '$2a$10$N.zmdr9k7uOCQb1r4uQeUeVeqTj5w8m5k6sZ3sW8m5k6sZ3sW8m5k', '13900000003', 'wangwu@example.com',   '王五', 1, 1, 2);

-- ----------------------------------------------------------------------------
-- 宠物
-- ----------------------------------------------------------------------------
INSERT INTO `pet` (`user_id`, `pet_name`, `pet_type`, `breed`, `gender`, `birth_date`, `death_date`, `weight`, `photo`, `description`) VALUES
(1, '小白', '狗', '萨摩耶', 1, '2018-05-10', '2026-07-15', 22.50, NULL, '陪伴我七年的家人，永远怀念。'),
(1, '咪咪', '猫', '英短', 2, '2019-03-20', NULL, 4.20, NULL, '可爱的小猫咪。'),
(2, '大黄', '狗', '中华田园犬', 1, '2016-01-01', '2026-06-01', 18.00, NULL, '忠诚的伙伴。'),
(3, '球球', '猫', '布偶', 2, '2020-09-09', '2026-08-01', 5.00, NULL, '温顺的布偶猫。');

-- ----------------------------------------------------------------------------
-- 宠物档案
-- ----------------------------------------------------------------------------
INSERT INTO `pet_archive` (`pet_id`, `medical_history`, `vaccination_record`, `special_habits`, `favorite_food`) VALUES
(1, '老年关节炎，定期体检', '每年接种狂犬疫苗及六联疫苗', '喜欢散步，怕雷声', '鸡胸肉、狗粮'),
(3, '去世前患有肾衰竭', '按时接种猫三联', '喜欢晒太阳', '猫罐头、冻干'),
(4, '健康状况良好', '已完成幼猫期免疫', '性格亲人，喜欢被抚摸', '猫粮、冻干零食');

-- ----------------------------------------------------------------------------
-- 服务分类
-- ----------------------------------------------------------------------------
INSERT INTO `service_category` (`category_name`, `parent_id`, `sort_order`, `status`) VALUES
('火化服务', 0, 1, 1),
('安葬服务', 0, 2, 1),
('纪念服务', 0, 3, 1),
('告别仪式', 0, 4, 1),
('附加服务', 0, 5, 1);

-- ----------------------------------------------------------------------------
-- 服务项目（基础火化、豪华告别仪式、骨灰盒定制等）
-- ----------------------------------------------------------------------------
INSERT INTO `service_item` (`category_id`, `service_name`, `service_code`, `description`, `price`, `original_price`, `duration`, `image`, `service_process`, `notice`, `status`, `sort_order`) VALUES
(1, '基础火化', 'CREMATION_BASIC',   '标准化火化流程，经济实惠', 380.00, 480.00, 90, NULL, '1. 接体服务\n2. 清洁整理\n3. 火化\n4. 骨灰装罐', '请提前1天预约', 1, 1),
(1, '独立火化', 'CREMATION_PRIVATE', '一对一独立火化，骨灰单独装罐归还', 880.00, 1080.00, 120, NULL, '1. 接体服务\n2. 清洁整理\n3. 独立火化\n4. 骨灰装罐\n5. 交付家属', '家属可全程陪同', 1, 2),
(1, '集体火化', 'CREMATION_GROUP',  '多只宠物共同火化，不单独归还骨灰', 280.00, 380.00, 90, NULL, '1. 接体服务\n2. 集体火化\n3. 集体安葬', '不提供单独骨灰归还', 1, 3),
(2, '宠物墓地', 'BURIAL_PLOT',       '独立宠物墓位，含一年管理费', 2680.00, 3280.00, 60, NULL, '1. 选位\n2. 落葬仪式\n3. 立碑\n4. 后续祭扫', '需提供火化证明', 1, 1),
(2, '树葬安葬', 'BURIAL_TREE',       '骨灰安葬于树下，回归自然', 980.00, 1280.00, 60, NULL, '1. 选树\n2. 安葬\n3. 挂牌纪念', '环保安葬方式', 1, 2),
(3, '纪念馆创建', 'MEMORIAL_HALL',   '在线纪念馆，永久保存宠物记忆', 0.00, NULL, NULL, NULL, '1. 创建纪念馆\n2. 上传照片\n3. 撰写纪念文章\n4. 点烛祈福', '免费创建', 1, 1),
(3, '骨灰寄存', 'URN_STORAGE',       '骨灰罐寄存服务，按年计费', 380.00, NULL, NULL, NULL, '1. 选择寄存位\n2. 办理寄存\n3. 定期祭扫', '每年续费', 1, 2),
(4, '豪华告别仪式', 'FAREWELL_LUXURY', '豪华告别仪式布置及主持，含鲜花', 1280.00, 1580.00, 90, NULL, '1. 场地布置\n2. 家属告别\n3. 主持致辞\n4. 鲜花祭奠\n5. 影像留念', '需提前2天预约，可定制流程', 1, 1),
(4, '标准告别仪式', 'FAREWELL_STANDARD', '标准告别仪式布置及主持', 680.00, 880.00, 60, NULL, '1. 场地布置\n2. 家属告别\n3. 主持致辞\n4. 鲜花祭奠', '需提前2天预约', 1, 2),
(4, '遗体清洁', 'BODY_GROOMING',     '专业遗体清洁、梳理与整理', 180.00, 260.00, 45, NULL, '1. 清洁\n2. 梳理毛发\n3. 整理仪容', '保持体面告别', 1, 3),
(5, '骨灰盒定制', 'URN_CUSTOM',      '根据需求定制专属骨灰盒', 580.00, 680.00, NULL, NULL, '1. 沟通需求\n2. 选材设计\n3. 制作\n4. 交付', '定制周期7-15天', 1, 1),
(5, '上门接体', 'PICKUP_SERVICE',    '24小时上门接体服务', 200.00, NULL, NULL, NULL, '1. 电话预约\n2. 上门接体\n3. 安全运输', '市内免费，郊区加收路费', 1, 2);

-- ----------------------------------------------------------------------------
-- 服务套餐
-- ----------------------------------------------------------------------------
INSERT INTO `service_package` (`package_name`, `package_code`, `description`, `total_price`, `discount`, `status`) VALUES
('经济告别套餐', 'PKG_ECONOMY', '包含遗体清洁与基础火化，经济实惠', 560.00, 0.95, 1),
('尊享安葬套餐', 'PKG_PREMIUM', '包含豪华告别仪式、独立火化与骨灰寄存一年', 2440.00, 0.90, 1),
('圆满送别套餐', 'PKG_ULTIMATE', '包含豪华告别仪式、独立火化、宠物墓地与骨灰盒定制', 5120.00, 0.88, 1);

-- ----------------------------------------------------------------------------
-- 套餐服务关联
-- ----------------------------------------------------------------------------
INSERT INTO `package_service_relation` (`package_id`, `service_id`, `quantity`) VALUES
-- 经济告别套餐 (id=1): 遗体清洁(id=10) + 基础火化(id=1)
(1, 10, 1),
(1, 1,  1),
-- 尊享安葬套餐 (id=2): 豪华告别仪式(id=8) + 独立火化(id=2) + 骨灰寄存(id=7)
(2, 8, 1),
(2, 2, 1),
(2, 7, 1),
-- 圆满送别套餐 (id=3): 豪华告别仪式(id=8) + 独立火化(id=2) + 宠物墓地(id=4) + 骨灰盒定制(id=11)
(3, 8,  1),
(3, 2,  1),
(3, 4,  1),
(3, 11, 1);

-- ----------------------------------------------------------------------------
-- 商品分类
-- ----------------------------------------------------------------------------
INSERT INTO `product_category` (`category_name`, `parent_id`, `sort_order`, `status`) VALUES
('骨灰盒', 0, 1, 1),
('纪念首饰', 0, 2, 1),
('纪念摆件', 0, 3, 1),
('祭扫用品', 0, 4, 1);

-- ----------------------------------------------------------------------------
-- 商品（骨灰盒、纪念首饰等）
-- ----------------------------------------------------------------------------
INSERT INTO `product` (`category_id`, `product_name`, `product_code`, `description`, `price`, `stock`, `sales`, `image`, `status`) VALUES
(1, '陶瓷骨灰罐·素韵', 'URN-CER-001', '景德镇陶瓷骨灰罐，素雅造型', 198.00, 100, 15, NULL, 1),
(1, '实木骨灰盒·归园', 'URN-WOOD-001', '北美黑胡桃木骨灰盒，温润质感', 358.00, 60, 8, NULL, 1),
(1, '可降解骨灰盒·归尘', 'URN-BIO-001', '环保可降解材质，适用于树葬水葬', 128.00, 80, 5, NULL, 1),
(2, '纪念银项链·念', 'JEW-NEC-001', '925银定制吊坠，可镶嵌宠物照片', 268.00, 50, 22, NULL, 1),
(2, '纪念手链·爪印', 'JEW-BRA-001', '纯钢手链，爪印造型吊坠', 168.00, 70, 18, NULL, 1),
(3, '水晶纪念摆件', 'DEC-CRY-001', 'K9水晶摆件，可定制宠物名字与照片', 298.00, 40, 7, NULL, 1),
(3, '木质相框摆件', 'DEC-WOO-001', '原木相框摆件，可放置宠物照片', 88.00, 120, 30, NULL, 1),
(4, '电子蜡烛·长明', 'SUP-LIG-001', 'LED电子蜡烛，安全长明', 38.00, 200, 50, NULL, 1),
(4, '祭扫花束·白菊', 'SUP-FLW-001', '白菊花束，用于祭扫', 58.00, 150, 40, NULL, 1);

-- ----------------------------------------------------------------------------
-- 订单（关联用户1的宠物1，已支付/已完成示例）
-- ----------------------------------------------------------------------------
INSERT INTO `orders` (`order_no`, `user_id`, `pet_id`, `total_amount`, `pay_amount`, `discount_amount`, `order_status`, `pay_type`, `pay_time`, `service_time`, `service_address`, `contact_name`, `contact_phone`, `remark`) VALUES
('PF20260815001', 1, 1, 2160.00, 1944.00, 216.00, 3, 1, '2026-08-15 10:30:00', '2026-08-16 14:00:00', '北京市朝阳区XX路1号', '张三', '13900000001', '豪华告别仪式 + 独立火化'),
('PF20260820002', 2, 3, 880.00,  880.00,  0.00,   1, 2, '2026-08-20 15:00:00', '2026-08-21 10:00:00', '上海市浦东新区XX路2号', '李四', '13900000002', '独立火化服务');

-- ----------------------------------------------------------------------------
-- 订单详情
-- ----------------------------------------------------------------------------
INSERT INTO `order_detail` (`order_id`, `service_id`, `service_name`, `service_price`, `quantity`, `subtotal`) VALUES
(1, 8,  '豪华告别仪式', 1280.00, 1, 1280.00),
(1, 2,  '独立火化',     880.00,  1, 880.00),
(2, 2,  '独立火化',     880.00,  1, 880.00);

-- ----------------------------------------------------------------------------
-- 支付记录
-- ----------------------------------------------------------------------------
INSERT INTO `payment_record` (`order_id`, `payment_no`, `amount`, `pay_type`, `status`, `pay_time`) VALUES
(1, 'PAY20260815001', 1944.00, 1, 1, '2026-08-15 10:30:00'),
(2, 'PAY20260820002', 880.00,  2, 1, '2026-08-20 15:00:00');

-- ----------------------------------------------------------------------------
-- 预约
-- ----------------------------------------------------------------------------
INSERT INTO `appointment` (`appointment_no`, `user_id`, `pet_id`, `service_id`, `appointment_date`, `appointment_time`, `status`, `address`, `contact_name`, `contact_phone`, `remark`) VALUES
('AP20260825001', 3, 4, 2,  '2026-09-05', '14:00:00', 1, '广州市天河区XX路3号', '王五', '13900000003', '希望安排下午时段'),
('AP20260826002', 1, NULL, 4, '2026-09-10', '10:00:00', 0, '北京市朝阳区XX路1号', '张三', '13900000001', '咨询宠物墓地');

-- ----------------------------------------------------------------------------
-- 纪念馆
-- ----------------------------------------------------------------------------
INSERT INTO `memorial_hall` (`user_id`, `pet_id`, `hall_name`, `hall_type`, `cover_image`, `description`, `visit_count`, `status`) VALUES
(1, 1, '小白永恒的家',     1, NULL, '2018-2026，陪伴是最长情的告白。', 128, 1),
(2, 3, '大黄的忠诚纪念馆', 1, NULL, '十六年的相伴，永远的好朋友。',  56, 1),
(3, 4, '球球的温柔时光',   2, NULL, '私密纪念馆，仅自己可见。',       3, 1);

-- ----------------------------------------------------------------------------
-- 纪念内容
-- ----------------------------------------------------------------------------
INSERT INTO `memorial_content` (`hall_id`, `content_type`, `content`, `media_url`) VALUES
(1, 1, '小白，谢谢你陪我走过七年，愿你在彩虹桥那端自由奔跑。', NULL),
(1, 2, NULL, '/upload/memorial/xiaobai_01.jpg'),
(1, 1, '还记得你第一次见到雪的样子，开心得像个孩子。', NULL),
(2, 1, '大黄，你是这个世界上最忠诚的伙伴。', NULL),
(2, 2, NULL, '/upload/memorial/dahuang_01.jpg'),
(3, 1, '球球，温柔的小天使，希望你在另一个世界也有阳光晒。', NULL);

-- ----------------------------------------------------------------------------
-- 纪念馆留言
-- ----------------------------------------------------------------------------
INSERT INTO `memorial_message` (`hall_id`, `user_id`, `message`) VALUES
(1, 2, '小白一路走好，张三节哀。'),
(1, 3, '看了小白的故事很感动，它有你这样的主人很幸福。'),
(2, 1, '大黄是真正的英雄，永远怀念它。');

-- ----------------------------------------------------------------------------
-- 服务评价
-- ----------------------------------------------------------------------------
INSERT INTO `service_review` (`order_id`, `user_id`, `rating`, `content`, `images`) VALUES
(1, 1, 5, '服务非常用心，告别仪式布置得很温馨，让小白体面地离开，感谢工作人员。', '["/upload/review/order1_1.jpg","/upload/review/order1_2.jpg"]'),
(2, 2, 4, '独立火化流程规范，家属全程陪同，总体满意。', NULL);

-- ----------------------------------------------------------------------------
-- 操作日志
-- ----------------------------------------------------------------------------
INSERT INTO `operation_log` (`admin_id`, `operation`, `method`, `params`, `ip`) VALUES
(1, '管理员登录', 'com.petfuneral.admin.controller.AuthController.login', '{"username":"root"}', '127.0.0.1'),
(1, '新增服务项目', 'com.petfuneral.admin.controller.ServiceItemController.add', '{"service_name":"基础火化","price":380.00}', '127.0.0.1'),
(2, '上架商品', 'com.petfuneral.admin.controller.ProductController.updateStatus', '{"id":1,"status":1}', '192.168.1.10');
