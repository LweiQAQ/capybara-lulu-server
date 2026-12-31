-- 水豚噜噜点菜 · MySQL 8 建表脚本（可重复执行）
-- 执行前请先创建数据库：CREATE DATABASE lulu DEFAULT CHARSET utf8mb4;

CREATE TABLE IF NOT EXISTS dish (
  id          BIGINT       NOT NULL COMMENT '主键（雪花 ID）',
  name        VARCHAR(64)  NOT NULL COMMENT '菜名',
  category    VARCHAR(32)  NOT NULL COMMENT '分类',
  minutes     INT          NOT NULL DEFAULT 0 COMMENT '预估时长（分钟）',
  note        VARCHAR(128) DEFAULT '' COMMENT '备注',
  image       VARCHAR(512) DEFAULT '' COMMENT '菜品图片',
  enable      TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '是否上架',
  icon        VARCHAR(32)  DEFAULT 'dish' COMMENT '图标 key',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_category (category),
  KEY idx_enable (enable)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '菜品';

CREATE TABLE IF NOT EXISTS order_info (
  id          BIGINT       NOT NULL COMMENT '主键（雪花 ID）',
  nickname    VARCHAR(64)  NOT NULL COMMENT '下单人昵称',
  user_id     VARCHAR(64)  DEFAULT '' COMMENT '下单用户 ID',
  status      VARCHAR(16)  NOT NULL DEFAULT 'wait' COMMENT 'wait/confirm/finish',
  message     VARCHAR(255) DEFAULT '' COMMENT '留言',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_status (status),
  KEY idx_created_at (created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '订单';

CREATE TABLE IF NOT EXISTS order_item (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  order_id    BIGINT       NOT NULL COMMENT '所属订单',
  dish_id     BIGINT       NOT NULL COMMENT '菜品 ID',
  name        VARCHAR(64)  NOT NULL COMMENT '菜品名快照',
  minutes     INT          NOT NULL DEFAULT 0 COMMENT '时长快照',
  quantity    INT          NOT NULL DEFAULT 1 COMMENT '份数',
  PRIMARY KEY (id),
  KEY idx_order_id (order_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '订单明细';

CREATE TABLE IF NOT EXISTS app_user (
  id          VARCHAR(64)  NOT NULL COMMENT '用户 ID',
  nickname    VARCHAR(64)  NOT NULL COMMENT '昵称',
  role        VARCHAR(16)  NOT NULL DEFAULT 'user' COMMENT 'admin/user',
  openid      VARCHAR(64)  DEFAULT NULL COMMENT '微信 openid',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_openid (openid)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '用户';