package com.lulu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("app_user")
public class AppUser {

  @TableId(type = IdType.INPUT)
  private String id;

  private String nickname;

  /** admin / user */
  private String role;

  private String openid;
}