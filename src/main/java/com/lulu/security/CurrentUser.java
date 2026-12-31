package com.lulu.security;

import lombok.AllArgsConstructor;
import lombok.Data;

/** 当前请求的用户上下文：登录身份 + 所属组 + 组内角色。 */
@Data
@AllArgsConstructor
public class CurrentUser {

  private String id;
  private String nickname;

  /** 所属家庭组，未加入为 null。 */
  private Long groupId;

  /** 组内角色 owner / member，未加入为 null。 */
  private String groupRole;

  /** 组名，未加入为 null。 */
  private String groupName;

  public boolean isLoggedIn() {
    return id != null && !id.isEmpty() && !"guest".equals(id);
  }

  public boolean hasGroup() {
    return groupId != null;
  }

  public boolean isOwner() {
    return "owner".equals(groupRole);
  }

  public static CurrentUser guest() {
    return new CurrentUser("guest", "游客", null, null, null);
  }
}