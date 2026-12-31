package com.lulu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/** 家庭成员关系。一个用户同一时间只允许一条记录（见 uk_user）。 */
@Data
@TableName("group_member")
public class GroupMember {

  @TableId(type = IdType.AUTO)
  private Long id;

  private Long groupId;

  private String userId;

  /** owner / member */
  private String role;

  /** pending / approved */
  private String status;

  private LocalDateTime appliedAt;

  private LocalDateTime approvedAt;

  public static final String ROLE_OWNER = "owner";
  public static final String ROLE_MEMBER = "member";
  public static final String STATUS_PENDING = "pending";
  public static final String STATUS_APPROVED = "approved";
}