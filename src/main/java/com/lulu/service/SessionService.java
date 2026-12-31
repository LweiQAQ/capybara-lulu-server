package com.lulu.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lulu.dto.GroupVO;
import com.lulu.dto.UserVO;
import com.lulu.entity.AppUser;
import com.lulu.entity.FamilyGroup;
import com.lulu.entity.GroupMember;
import com.lulu.mapper.AppUserMapper;
import com.lulu.mapper.FamilyGroupMapper;
import com.lulu.mapper.GroupMemberMapper;
import com.lulu.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 根据用户 ID 实时装载「用户 + 所属组 + 组内角色」上下文。 */
@Service
@RequiredArgsConstructor
public class SessionService {

  private final AppUserMapper appUserMapper;
  private final GroupMemberMapper groupMemberMapper;
  private final FamilyGroupMapper familyGroupMapper;

  public CurrentUser build(String userId) {
    if (userId == null || userId.isEmpty()) {
      return CurrentUser.guest();
    }
    AppUser user = appUserMapper.selectById(userId);
    if (user == null) {
      return CurrentUser.guest();
    }
    GroupMember member = approvedMembership(userId);
    if (member == null) {
      return new CurrentUser(user.getId(), user.getNickname(), null, null, null);
    }
    FamilyGroup group = familyGroupMapper.selectById(member.getGroupId());
    if (group == null) {
      return new CurrentUser(user.getId(), user.getNickname(), null, null, null);
    }
    return new CurrentUser(user.getId(), user.getNickname(), group.getId(), member.getRole(),
        group.getName());
  }

  public UserVO buildUserVO(String userId) {
    AppUser user = appUserMapper.selectById(userId);
    if (user == null) {
      return new UserVO("guest", "游客", "", null, null, null);
    }
    String avatar = user.getAvatar() == null ? "" : user.getAvatar();
    GroupMember approved = approvedMembership(userId);
    if (approved != null) {
      return new UserVO(user.getId(), user.getNickname(), avatar, approved.getRole(),
          toGroupVO(approved.getGroupId()), null);
    }
    GroupMember pending = groupMemberMapper.selectOne(
        Wrappers.<GroupMember>lambdaQuery()
            .eq(GroupMember::getUserId, userId)
            .eq(GroupMember::getStatus, GroupMember.STATUS_PENDING)
            .last("limit 1"));
    GroupVO pendingGroup = pending == null ? null : toGroupVO(pending.getGroupId());
    return new UserVO(user.getId(), user.getNickname(), avatar, null, null, pendingGroup);
  }

  public GroupVO toGroupVO(Long groupId) {
    FamilyGroup group = familyGroupMapper.selectById(groupId);
    if (group == null) {
      return null;
    }
    long count = groupMemberMapper.selectCount(
        Wrappers.<GroupMember>lambdaQuery()
            .eq(GroupMember::getGroupId, groupId)
            .eq(GroupMember::getStatus, GroupMember.STATUS_APPROVED));
    return new GroupVO(group.getId(), group.getName(), group.getInviteCode(), group.getOwnerId(), count);
  }

  private GroupMember approvedMembership(String userId) {
    return groupMemberMapper.selectOne(
        Wrappers.<GroupMember>lambdaQuery()
            .eq(GroupMember::getUserId, userId)
            .eq(GroupMember::getStatus, GroupMember.STATUS_APPROVED)
            .last("limit 1"));
  }
}