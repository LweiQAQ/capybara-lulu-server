package com.lulu.controller;

import com.lulu.common.ApiResponse;
import com.lulu.dto.UserVO;
import com.lulu.security.CurrentUser;
import com.lulu.security.UserContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

  @GetMapping("/users/me")
  public ApiResponse<UserVO> me() {
    CurrentUser user = UserContext.get();
    return ApiResponse.ok(new UserVO(user.getId(), user.getNickname(), user.getRole()));
  }
}