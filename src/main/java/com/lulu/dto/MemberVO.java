package com.lulu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 成员 / 待审核申请人。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MemberVO {

  private String userId;
  private String nickname;
  private String avatar;
  private String role;
  private String status;
}