package com.lulu.mapper;

import com.lulu.dto.DishRank;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

/** 复杂聚合查询，SQL 写在 resources/mapper/StatsMapper.xml。 */
@Mapper
public interface StatsMapper {

  /** 已完成订单里的菜品热度排行。 */
  List<DishRank> rankingOfFinished();
}