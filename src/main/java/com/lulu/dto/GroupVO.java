package com.lulu.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 家庭组视图对象。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupVO {

  @JsonSerialize(using = ToStringSerializer.class)
  private Long id;

  private String name;
  private String inviteCode;
  private String ownerId;

  /** 已通过审核的成员数（含组长）。 */
  private long memberCount;
}