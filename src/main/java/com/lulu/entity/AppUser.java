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

  private String nickname;

  private String openid;
}