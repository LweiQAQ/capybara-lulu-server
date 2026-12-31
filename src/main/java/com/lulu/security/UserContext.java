package com.lulu.security;

import com.lulu.common.BizException;

/** 当前请求的用户上下文（ThreadLocal）。 */
public final class UserContext {

  private static final ThreadLocal<CurrentUser> HOLDER = new ThreadLocal<CurrentUser>();

  private UserContext() {
  }

  public static void set(CurrentUser user) {
    HOLDER.set(user);
  }

  public static CurrentUser get() {
    CurrentUser user = HOLDER.get();
    return user == null ? CurrentUser.guest() : user;
  }

  public static void clear() {
    HOLDER.remove();
  }

  public static CurrentUser requireAdmin() {
    CurrentUser user = get();
    if (!user.isAdmin()) {
      throw BizException.forbidden("需要管理员权限");
    }
    return user;
  }
}