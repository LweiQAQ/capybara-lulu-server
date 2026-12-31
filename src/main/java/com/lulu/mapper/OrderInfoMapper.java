package com.lulu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lulu.entity.OrderInfo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderInfoMapper extends BaseMapper<OrderInfo> {
}