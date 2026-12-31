package com.lulu.dto;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 成员管理视图：已通过成员 + 待审核申请人。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupMembersVO {

  private List<MemberVO> members = new ArrayList<MemberVO>();
  private List<MemberVO> pending = new ArrayList<MemberVO>();
}