-- 水豚噜噜点菜 · MySQL 8 建表脚本（可重复执行）
-- 执行前请先创建数据库：CREATE DATABASE lulu DEFAULT CHARSET utf8mb4;

CREATE TABLE IF NOT EXISTS app_user (
  id          VARCHAR(64)  NOT NULL COMMENT '用户 ID',
  nickname    VARCHAR(64)  DEFAULT NULL COMMENT '昵称（微信登录后由用户设置）',
  avatar      VARCHAR(255) DEFAULT '' COMMENT '头像相对路径',
  openid      VARCHAR(64)  DEFAULT NULL COMMENT '微信 openid',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_openid (openid)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '用户';

CREATE TABLE IF NOT EXISTS family_group (
  id          BIGINT       NOT NULL COMMENT '主键（雪花 ID）',
  name        VARCHAR(32)  NOT NULL COMMENT '家庭组名称',
  invite_code VARCHAR(8)   NOT NULL COMMENT '6 位邀请码',
  owner_id    VARCHAR(64)  NOT NULL COMMENT '组长用户 ID',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_invite_code (invite_code),
  KEY idx_owner (owner_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '家庭组';

CREATE TABLE IF NOT EXISTS group_member (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  group_id    BIGINT       NOT NULL COMMENT '所属家庭组',
  user_id     VARCHAR(64)  NOT NULL COMMENT '用户 ID',
  role        VARCHAR(16)  NOT NULL DEFAULT 'member' COMMENT 'owner/member',
  status      VARCHAR(16)  NOT NULL DEFAULT 'pending' COMMENT 'pending/approved',
  applied_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  approved_at DATETIME     DEFAULT NULL COMMENT '通过时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user (user_id),
  KEY idx_group (group_id),
  KEY idx_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '家庭成员';

CREATE TABLE IF NOT EXISTS dish (
  id          BIGINT       NOT NULL COMMENT '主键（雪花 ID）',
  group_id    BIGINT       NOT NULL COMMENT '所属家庭组',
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
  KEY idx_group (group_id),
  KEY idx_category (category),
  KEY idx_enable (enable)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '菜品';

CREATE TABLE IF NOT EXISTS order_info (
  id          BIGINT       NOT NULL COMMENT '主键（雪花 ID）',
  group_id    BIGINT       NOT NULL COMMENT '所属家庭组',
  nickname    VARCHAR(64)  NOT NULL COMMENT '下单人昵称',
  user_id     VARCHAR(64)  DEFAULT '' COMMENT '下单用户 ID',
  status      VARCHAR(16)  NOT NULL DEFAULT 'wait' COMMENT 'wait/confirm/finish',
  message     VARCHAR(255) DEFAULT '' COMMENT '留言',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_group (group_id),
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