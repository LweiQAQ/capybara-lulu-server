package com.lulu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lulu.entity.AppUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AppUserMapper extends BaseMapper<AppUser> {
}