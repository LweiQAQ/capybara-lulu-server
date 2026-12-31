-- 从旧版（全局菜单）升级到 v2（家庭组）的迁移脚本。
-- 仅对"已经存在旧表结构"的数据库执行一次；全新库直接由 schema.sql 建表，无需执行本文件。
-- 注意：本项目历史数据均为测试数据，若不需要保留，可改为删库重建。

CREATE TABLE IF NOT EXISTS family_group (
  id          BIGINT       NOT NULL,
  name        VARCHAR(32)  NOT NULL,
  invite_code VARCHAR(8)   NOT NULL,
  owner_id    VARCHAR(64)  NOT NULL,
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_invite_code (invite_code),
  KEY idx_owner (owner_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS group_member (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  group_id    BIGINT       NOT NULL,
  user_id     VARCHAR(64)  NOT NULL,
  role        VARCHAR(16)  NOT NULL DEFAULT 'member',
  status      VARCHAR(16)  NOT NULL DEFAULT 'pending',
  applied_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  approved_at DATETIME     DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user (user_id),
  KEY idx_group (group_id),
  KEY idx_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- app_user.role 废弃（角色改由 group_member 决定）
ALTER TABLE app_user DROP COLUMN role;

-- 菜品与订单增加家庭组归属
ALTER TABLE dish ADD COLUMN group_id BIGINT NOT NULL DEFAULT 0 COMMENT '所属家庭组' AFTER id;
ALTER TABLE order_info ADD COLUMN group_id BIGINT NOT NULL DEFAULT 0 COMMENT '所属家庭组' AFTER id;

-- 头像与可空昵称（微信登录后再设置昵称 / 头像）
ALTER TABLE app_user MODIFY nickname VARCHAR(64) DEFAULT NULL;
ALTER TABLE app_user ADD COLUMN avatar VARCHAR(255) DEFAULT '' AFTER nickname;
