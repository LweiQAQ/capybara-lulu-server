package com.lulu.controller;

import com.lulu.common.ApiResponse;
import com.lulu.dto.UserVO;
import com.lulu.security.CurrentUser;
import com.lulu.security.UserContext;
import com.lulu.service.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UserController {

  private final SessionService sessionService;

  @GetMapping("/users/me")
  public ApiResponse<UserVO> me() {
    CurrentUser user = UserContext.get();
    if (!user.isLoggedIn()) {
      return ApiResponse.ok(new UserVO("guest", "游客", null, null, null));
    }
    return ApiResponse.ok(sessionService.buildUserVO(user.getId()));
  }
}