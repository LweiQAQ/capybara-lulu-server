package com.lulu.dto;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
public class StatsVO {

  private long totalOrders;
  private long finishedOrders;
  private List<RankRow> ranking = new ArrayList<RankRow>();

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  public static class RankRow {
    private String name;
    private int n;
  }
}