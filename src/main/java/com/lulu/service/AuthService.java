package com.lulu.service;

import com.lulu.dto.DevLoginRequest;
import com.lulu.dto.LoginResponse;
import com.lulu.dto.WechatLoginRequest;
import com.lulu.entity.AppUser;
import com.lulu.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AuthService {

  private final UserService userService;
  private final WechatService wechatService;
  private final SessionService sessionService;
  private final JwtUtil jwtUtil;

  /** 本地联调登录：直接指定角色，仅开发使用。 */
  public LoginResponse devLogin(DevLoginRequest request) {
    String role = "admin".equals(request.getRole()) ? "admin" : "user";
    AppUser user = new AppUser();
    user.setId("dev_" + role);
    user.setNickname(StringUtils.hasText(request.getNickname())
        ? request.getNickname()
        : ("admin".equals(role) ? "组长" : "成员"));
    return toResponse(userService.save(user));
  }

  /** 正式登录：code2session 换 openid 后签发令牌。 */
  public LoginResponse wechatLogin(WechatLoginRequest request) {
    String openid = wechatService.code2session(request.getCode());
    AppUser user = userService.byOpenid(openid);
    if (user == null) {
      user = new AppUser();
      user.setId("wx_" + Integer.toHexString(openid.hashCode()));
      user.setOpenid(openid);
      user.setNickname(StringUtils.hasText(request.getNickname())
          ? request.getNickname()
          : ("用户" + Integer.toHexString(openid.hashCode()).substring(0, 4)));
    } else if (StringUtils.hasText(request.getNickname())) {
      user.setNickname(request.getNickname());
    }
    return toResponse(userService.save(user));
  }

  private LoginResponse toResponse(AppUser user) {
    return new LoginResponse(jwtUtil.issue(user.getId()), sessionService.buildUserVO(user.getId()));
  }
}