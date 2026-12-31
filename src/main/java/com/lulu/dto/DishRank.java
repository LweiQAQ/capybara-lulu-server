package com.lulu.dto;

import lombok.Data;

/** 菜品热度排行行（来自 XML 聚合查询）。 */
@Data
public class DishRank {

  private String name;
  private int n;
}