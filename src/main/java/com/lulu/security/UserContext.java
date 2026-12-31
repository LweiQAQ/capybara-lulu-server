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

  /** 需要已登录（微信登录）。 */
  public static CurrentUser requireLogin() {
    CurrentUser user = get();
    if (!user.isLoggedIn()) {
      throw BizException.unauthorized("请先登录");
    }
    return user;
  }

  /** 需要已经归入某个家庭组（且已通过审核）。 */
  public static CurrentUser requireMember() {
    CurrentUser user = requireLogin();
    if (!user.hasGroup()) {
      throw BizException.forbidden("请先创建或加入家庭组");
    }
    return user;
  }

  /** 需要组长（本组管理员）权限。 */
  public static CurrentUser requireOwner() {
    CurrentUser user = requireMember();
    if (!user.isOwner()) {
      throw BizException.forbidden("需要组长权限");
    }
    return user;
  }
}