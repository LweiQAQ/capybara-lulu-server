package com.lulu.controller;

import com.lulu.common.ApiResponse;
import com.lulu.dto.DevLoginRequest;
import com.lulu.dto.LoginResponse;
import com.lulu.dto.WechatLoginRequest;
import com.lulu.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController {

  private final AuthService authService;

  /** 正式登录：code2session 换 openid，再签发令牌。 */
  @PostMapping("/auth/wechat")
  public ApiResponse<LoginResponse> wechat(@RequestBody WechatLoginRequest request) {
    return ApiResponse.ok(authService.wechatLogin(request));
  }

  /** 本地联调登录：直接指定角色，仅开发使用。 */
  @PostMapping("/auth/dev-login")
  public ApiResponse<LoginResponse> devLogin(@RequestBody DevLoginRequest request) {
    return ApiResponse.ok(authService.devLogin(request));
  }
}