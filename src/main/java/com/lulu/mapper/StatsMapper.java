package com.lulu.mapper;

import com.lulu.dto.DishRank;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 复杂聚合查询，SQL 写在 resources/mapper/StatsMapper.xml。 */
@Mapper
public interface StatsMapper {

  /** 指定家庭组内，已完成订单的菜品热度排行。 */
  List<DishRank> rankingOfFinished(@Param("groupId") Long groupId);
}