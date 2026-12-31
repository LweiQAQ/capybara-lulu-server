package com.lulu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import java.time.LocalDateTime;
import lombok.Data;

/** 家庭组：由组长创建，凭邀请码加入。 */
@Data
@TableName("family_group")
public class FamilyGroup {

  @TableId(type = IdType.ASSIGN_ID)
  @JsonSerialize(using = ToStringSerializer.class)
  private Long id;

  private String name;

  /** 6 位邀请码，唯一。 */
  private String inviteCode;

  /** 组长用户 ID。 */
  private String ownerId;

  private LocalDateTime createdAt;
}