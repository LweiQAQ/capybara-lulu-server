package com.lulu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/** 用户身份。角色不再全局存储，改由 group_member 按组决定。 */
@Data
@TableName("app_user")
public class AppUser {

  @TableId(type = IdType.INPUT)
  private String id;

  /** 微信登录后由用户自行设置，未设置为 null。 */
  private String nickname;

  /** 头像相对路径，如 /files/avatar/xxx.png。 */
  private String avatar;

  private String openid;
}