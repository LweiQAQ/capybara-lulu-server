package com.lulu.controller;

import com.lulu.common.ApiResponse;
import com.lulu.dto.UpdateNicknameRequest;
import com.lulu.dto.UserVO;
import com.lulu.security.CurrentUser;
import com.lulu.security.UserContext;
import com.lulu.service.FileStorageService;
import com.lulu.service.SessionService;
import com.lulu.service.UserService;
import java.util.Collections;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
public class UserController {

  private final SessionService sessionService;
  private final UserService userService;
  private final FileStorageService fileStorageService;

  @GetMapping("/users/me")
  public ApiResponse<UserVO> me() {
    CurrentUser user = UserContext.get();
    if (!user.isLoggedIn()) {
      return ApiResponse.ok(new UserVO("guest", "游客", "", null, null, null));
    }
    return ApiResponse.ok(sessionService.buildUserVO(user.getId()));
  }

  /** 微信登录后设置昵称。 */
  @PutMapping("/users/me/nickname")
  public ApiResponse<UserVO> updateNickname(@RequestBody UpdateNicknameRequest request) {
    CurrentUser user = UserContext.requireLogin();
    userService.updateNickname(user.getId(), request.getNickname());
    return ApiResponse.ok(sessionService.buildUserVO(user.getId()));
  }

  /** 上传头像（multipart 字段名 file），返回相对路径。 */
  @PostMapping("/users/me/avatar")
  public ApiResponse<Map<String, Object>> uploadAvatar(@RequestParam("file") MultipartFile file) {
    CurrentUser user = UserContext.requireLogin();
    String url = fileStorageService.storeAvatar(user.getId(), file);
    userService.updateAvatar(user.getId(), url);
    return ApiResponse.ok(Collections.<String, Object>singletonMap("url", url));
  }
}