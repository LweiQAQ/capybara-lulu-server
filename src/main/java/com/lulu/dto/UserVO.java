package com.lulu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 当前用户 + 所属组信息。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserVO {

  private String id;
  private String nickname;

  /** 头像相对路径，未设置为空串。 */
  private String avatar;

  /** owner / member；未加入任何组为 null。 */
  private String groupRole;

  /** 已通过审核的家庭组；无则为 null。 */
  private GroupVO group;

  /** 待审核的申请（存在即表示正在等待组长通过）；无则为 null。 */
  private GroupVO pendingGroup;
}