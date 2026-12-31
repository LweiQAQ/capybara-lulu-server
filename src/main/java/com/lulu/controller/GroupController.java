package com.lulu.controller;

import com.lulu.common.ApiResponse;
import com.lulu.dto.CreateGroupRequest;
import com.lulu.dto.GroupMembersVO;
import com.lulu.dto.GroupVO;
import com.lulu.dto.JoinGroupRequest;
import com.lulu.dto.RenameGroupRequest;
import com.lulu.security.CurrentUser;
import com.lulu.security.UserContext;
import com.lulu.service.GroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/groups")
@RequiredArgsConstructor
public class GroupController {

  private final GroupService groupService;

  /** 创建家庭组，创建者成为组长。 */
  @PostMapping
  public ApiResponse<GroupVO> create(@RequestBody CreateGroupRequest request) {
    CurrentUser user = UserContext.requireLogin();
    return ApiResponse.ok(groupService.create(user.getId(), request.getName()));
  }

  @GetMapping("/current")
  public ApiResponse<GroupVO> current() {
    return ApiResponse.ok(groupService.current(UserContext.get().getId()));
  }

  @PutMapping("/current")
  public ApiResponse<GroupVO> rename(@RequestBody RenameGroupRequest request) {
    CurrentUser user = UserContext.requireLogin();
    return ApiResponse.ok(groupService.rename(user.getId(), request.getName()));
  }

  /** 解散组：成员回到未组状态，组内数据归档保留。 */
  @DeleteMapping("/current")
  public ApiResponse<Void> dissolve() {
    CurrentUser user = UserContext.requireLogin();
    groupService.dissolve(user.getId());
    return ApiResponse.ok(null);
  }

  /** 凭邀请码申请加入。 */
  @PostMapping("/join")
  public ApiResponse<GroupVO> join(@RequestBody JoinGroupRequest request) {
    CurrentUser user = UserContext.requireLogin();
    return ApiResponse.ok(groupService.join(user.getId(), request.getCode()));
  }

  @DeleteMapping("/join")
  public ApiResponse<Void> cancelJoin() {
    CurrentUser user = UserContext.requireLogin();
    groupService.cancelJoin(user.getId());
    return ApiResponse.ok(null);
  }

  @GetMapping("/members")
  public ApiResponse<GroupMembersVO> members() {
    return ApiResponse.ok(groupService.members(UserContext.requireOwner().getId()));
  }

  @PutMapping("/members/{userId}/approve")
  public ApiResponse<Void> approve(@PathVariable("userId") String userId) {
    groupService.approve(UserContext.requireOwner().getId(), userId);
    return ApiResponse.ok(null);
  }

  @PutMapping("/members/{userId}/reject")
  public ApiResponse<Void> reject(@PathVariable("userId") String userId) {
    groupService.reject(UserContext.requireOwner().getId(), userId);
    return ApiResponse.ok(null);
  }

  @DeleteMapping("/members/{userId}")
  public ApiResponse<Void> remove(@PathVariable("userId") String userId) {
    groupService.removeMember(UserContext.requireOwner().getId(), userId);
    return ApiResponse.ok(null);
  }
}