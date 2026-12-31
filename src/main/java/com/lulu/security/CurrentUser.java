package com.lulu.security;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CurrentUser {

  private String id;
  private String nickname;
  private String role;

  public boolean isAdmin() {
    return "admin".equals(role);
  }

  public static CurrentUser guest() {
    return new CurrentUser("guest", "噜噜", "user");
  }
}