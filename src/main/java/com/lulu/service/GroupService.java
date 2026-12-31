package com.lulu.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lulu.common.BizException;
import com.lulu.dto.GroupMembersVO;
import com.lulu.dto.GroupVO;
import com.lulu.dto.MemberVO;
import com.lulu.entity.AppUser;
import com.lulu.entity.FamilyGroup;
import com.lulu.entity.GroupMember;
import com.lulu.mapper.AppUserMapper;
import com.lulu.mapper.FamilyGroupMapper;
import com.lulu.mapper.GroupMemberMapper;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/** 家庭组：创建 / 加入 / 审核 / 成员管理 / 解散。 */
@Service
@RequiredArgsConstructor
public class GroupService {

  private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
  private static final int CODE_LENGTH = 6;
  private static final SecureRandom RANDOM = new SecureRandom();

  private final FamilyGroupMapper groupMapper;
  private final GroupMemberMapper memberMapper;
  private final AppUserMapper appUserMapper;

  @Transactional
  public GroupVO create(String userId, String name) {
    GroupMember exist = membership(userId);
    if (exist != null && GroupMember.STATUS_APPROVED.equals(exist.getStatus())) {
      throw BizException.badRequest("你已在一个家庭组中，请先退出或解散");
    }
    LocalDateTime now = LocalDateTime.now();
    FamilyGroup group = new FamilyGroup();
    group.setName(normalizeName(name));
    group.setOwnerId(userId);
    group.setInviteCode(newInviteCode());
    group.setCreatedAt(now);
    groupMapper.insert(group);

    GroupMember member = exist != null ? exist : new GroupMember();
    member.setGroupId(group.getId());
    member.setUserId(userId);
    member.setRole(GroupMember.ROLE_OWNER);
    member.setStatus(GroupMember.STATUS_APPROVED);
    member.setAppliedAt(now);
    member.setApprovedAt(now);
    save(member);
    return toGroupVO(group);
  }

  public GroupVO current(String userId) {
    GroupMember member = approvedMembership(userId);
    return member == null ? null : toGroupVO(groupMapper.selectById(member.getGroupId()));
  }

  @Transactional
  public GroupVO rename(String ownerId, String name) {
    GroupMember member = requireOwnedGroup(ownerId);
    FamilyGroup group = groupMapper.selectById(member.getGroupId());
    group.setName(normalizeName(name));
    groupMapper.updateById(group);
    return toGroupVO(group);
  }

  /** 解散组：删除组成员关系，菜品与订单保留归档（不可见）。 */
  @Transactional
  public void dissolve(String ownerId) {
    GroupMember member = requireOwnedGroup(ownerId);
    Long groupId = member.getGroupId();
    memberMapper.delete(Wrappers.<GroupMember>lambdaQuery().eq(GroupMember::getGroupId, groupId));
    groupMapper.deleteById(groupId);
  }

  @Transactional
  public GroupVO join(String userId, String code) {
    if (!StringUtils.hasText(code)) {
      throw BizException.badRequest("请输入邀请码");
    }
    String normalized = code.trim().toUpperCase();
    FamilyGroup group = groupMapper.selectOne(
        Wrappers.<FamilyGroup>lambdaQuery().eq(FamilyGroup::getInviteCode, normalized).last("limit 1"));
    if (group == null) {
      throw BizException.notFound("邀请码不存在");
    }
    GroupMember exist = membership(userId);
    if (exist != null) {
      if (GroupMember.STATUS_APPROVED.equals(exist.getStatus())) {
        throw exist.getGroupId().equals(group.getId())
            ? BizException.badRequest("你已经在该家庭组中")
            : BizException.badRequest("你已在另一个家庭组中，请先退出");
      }
      if (GroupMember.STATUS_PENDING.equals(exist.getStatus())) {
        throw exist.getGroupId().equals(group.getId())
            ? BizException.badRequest("申请审核中，请等待组长通过")
            : BizException.badRequest("你已有待审核的申请，请先撤销");
      }
    }
    GroupMember member = exist != null ? exist : new GroupMember();
    member.setGroupId(group.getId());
    member.setUserId(userId);
    member.setRole(GroupMember.ROLE_MEMBER);
    member.setStatus(GroupMember.STATUS_PENDING);
    member.setAppliedAt(LocalDateTime.now());
    member.setApprovedAt(null);
    save(member);
    return toGroupVO(group);
  }

  @Transactional
  public void cancelJoin(String userId) {
    GroupMember member = membership(userId);
    if (member != null && GroupMember.STATUS_PENDING.equals(member.getStatus())) {
      memberMapper.deleteById(member.getId());
    }
  }

  public GroupMembersVO members(String ownerId) {
    GroupMember owner = requireOwnedGroup(ownerId);
    Long groupId = owner.getGroupId();
    List<GroupMember> approved = memberMapper.selectList(
        Wrappers.<GroupMember>lambdaQuery()
            .eq(GroupMember::getGroupId, groupId)
            .eq(GroupMember::getStatus, GroupMember.STATUS_APPROVED)
            .orderByAsc(GroupMember::getRole));
    List<GroupMember> pending = memberMapper.selectList(
        Wrappers.<GroupMember>lambdaQuery()
            .eq(GroupMember::getGroupId, groupId)
            .eq(GroupMember::getStatus, GroupMember.STATUS_PENDING)
            .orderByAsc(GroupMember::getAppliedAt));
    return new GroupMembersVO(toMemberVOs(approved), toMemberVOs(pending));
  }

  @Transactional
  public void approve(String ownerId, String targetUserId) {
    GroupMember owner = requireOwnedGroup(ownerId);
    GroupMember target = pendingMember(owner.getGroupId(), targetUserId);
    if (target == null) {
      throw BizException.notFound("待审核申请不存在");
    }
    target.setStatus(GroupMember.STATUS_APPROVED);
    target.setApprovedAt(LocalDateTime.now());
    memberMapper.updateById(target);
  }

  @Transactional
  public void reject(String ownerId, String targetUserId) {
    GroupMember owner = requireOwnedGroup(ownerId);
    GroupMember target = pendingMember(owner.getGroupId(), targetUserId);
    if (target == null) {
      throw BizException.notFound("待审核申请不存在");
    }
    memberMapper.deleteById(target.getId());
  }

  @Transactional
  public void removeMember(String ownerId, String targetUserId) {
    GroupMember owner = requireOwnedGroup(ownerId);
    if (owner.getUserId().equals(targetUserId)) {
      throw BizException.badRequest("不能移除组长自己");
    }
    GroupMember target = memberMapper.selectOne(
        Wrappers.<GroupMember>lambdaQuery()
            .eq(GroupMember::getGroupId, owner.getGroupId())
            .eq(GroupMember::getUserId, targetUserId)
            .eq(GroupMember::getStatus, GroupMember.STATUS_APPROVED)
            .last("limit 1"));
    if (target == null) {
      throw BizException.notFound("成员不存在");
    }
    memberMapper.deleteById(target.getId());
  }

  /** 组长 openid，用于订单通知。 */
  public String ownerOpenid(Long groupId) {
    FamilyGroup group = groupMapper.selectById(groupId);
    if (group == null) {
      return null;
    }
    AppUser owner = appUserMapper.selectById(group.getOwnerId());
    return owner == null ? null : owner.getOpenid();
  }

  public GroupMember approvedMembership(String userId) {
    GroupMember member = membership(userId);
    return member != null && GroupMember.STATUS_APPROVED.equals(member.getStatus()) ? member : null;
  }

  private GroupMember membership(String userId) {
    return memberMapper.selectOne(
        Wrappers.<GroupMember>lambdaQuery().eq(GroupMember::getUserId, userId).last("limit 1"));
  }

  private GroupMember pendingMember(Long groupId, String userId) {
    return memberMapper.selectOne(
        Wrappers.<GroupMember>lambdaQuery()
            .eq(GroupMember::getGroupId, groupId)
            .eq(GroupMember::getUserId, userId)
            .eq(GroupMember::getStatus, GroupMember.STATUS_PENDING)
            .last("limit 1"));
  }

  private GroupMember requireOwnedGroup(String ownerId) {
    GroupMember member = approvedMembership(ownerId);
    if (member == null) {
      throw BizException.forbidden("你还没有家庭组");
    }
    if (!GroupMember.ROLE_OWNER.equals(member.getRole())) {
      throw BizException.forbidden("需要组长权限");
    }
    return member;
  }

  private void save(GroupMember member) {
    if (member.getId() == null) {
      memberMapper.insert(member);
    } else {
      memberMapper.updateById(member);
    }
  }

  private List<MemberVO> toMemberVOs(List<GroupMember> list) {
    List<MemberVO> result = new ArrayList<MemberVO>();
    for (GroupMember member : list) {
      AppUser user = appUserMapper.selectById(member.getUserId());
      String avatar = user == null || user.getAvatar() == null ? "" : user.getAvatar();
      result.add(new MemberVO(member.getUserId(),
          user == null || !StringUtils.hasText(user.getNickname()) ? "未设置昵称" : user.getNickname(),
          avatar, member.getRole(), member.getStatus()));
    }
    return result;
  }

  private GroupVO toGroupVO(FamilyGroup group) {
    if (group == null) {
      return null;
    }
    long count = memberMapper.selectCount(
        Wrappers.<GroupMember>lambdaQuery()
            .eq(GroupMember::getGroupId, group.getId())
            .eq(GroupMember::getStatus, GroupMember.STATUS_APPROVED));
    return new GroupVO(group.getId(), group.getName(), group.getInviteCode(), group.getOwnerId(), count);
  }

  private static String normalizeName(String name) {
    if (!StringUtils.hasText(name) || name.trim().isEmpty()) {
      throw BizException.badRequest("请填写家庭组名称");
    }
    String trimmed = name.trim();
    return trimmed.length() > 32 ? trimmed.substring(0, 32) : trimmed;
  }

  private String newInviteCode() {
    for (int attempt = 0; attempt < 20; attempt++) {
      StringBuilder sb = new StringBuilder(CODE_LENGTH);
      for (int i = 0; i < CODE_LENGTH; i++) {
        sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
      }
      String code = sb.toString();
      if (groupMapper.selectCount(
          Wrappers.<FamilyGroup>lambdaQuery().eq(FamilyGroup::getInviteCode, code)) == 0) {
        return code;
      }
    }
    throw new BizException(500, "邀请码生成失败，请重试");
  }
}