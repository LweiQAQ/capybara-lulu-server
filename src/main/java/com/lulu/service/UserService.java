package com.lulu.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lulu.common.BizException;
import com.lulu.entity.AppUser;
import com.lulu.mapper.AppUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class UserService {

  private static final int MAX_NICKNAME_LENGTH = 16;

  private final AppUserMapper appUserMapper;
  private final FileStorageService fileStorageService;

  public AppUser save(AppUser user) {
    if (appUserMapper.selectById(user.getId()) == null) {
      appUserMapper.insert(user);
    } else {
      appUserMapper.updateById(user);
    }
    return appUserMapper.selectById(user.getId());
  }

  public AppUser byId(String id) {
    return StringUtils.hasText(id) ? appUserMapper.selectById(id) : null;
  }

  public AppUser byOpenid(String openid) {
    if (!StringUtils.hasText(openid)) {
      return null;
    }
    return appUserMapper.selectOne(
        Wrappers.<AppUser>lambdaQuery().eq(AppUser::getOpenid, openid).last("limit 1"));
  }

  /** 微信登录后由用户设置昵称。 */
  public void updateNickname(String userId, String nickname) {
    String trimmed = nickname == null ? "" : nickname.trim();
    if (trimmed.isEmpty()) {
      throw BizException.badRequest("昵称不能为空");
    }
    if (trimmed.length() > MAX_NICKNAME_LENGTH) {
      throw BizException.badRequest("昵称最多 " + MAX_NICKNAME_LENGTH + " 个字符");
    }
    AppUser patch = new AppUser();
    patch.setId(userId);
    patch.setNickname(trimmed);
    appUserMapper.updateById(patch);
  }

  /** 更新头像并清理旧文件。 */
  public void updateAvatar(String userId, String url) {
    AppUser current = appUserMapper.selectById(userId);
    if (current != null) {
      fileStorageService.deleteIfLocal(current.getAvatar());
    }
    AppUser patch = new AppUser();
    patch.setId(userId);
    patch.setAvatar(url);
    appUserMapper.updateById(patch);
  }
}