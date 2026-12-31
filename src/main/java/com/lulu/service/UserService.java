package com.lulu.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lulu.entity.AppUser;
import com.lulu.mapper.AppUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class UserService {

  private final AppUserMapper appUserMapper;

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
}