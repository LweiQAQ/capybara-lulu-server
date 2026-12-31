package com.lulu.dto;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class CreateOrderRequest {

  private List<Item> items = new ArrayList<Item>();
  private String message;

  @Data
  public static class Item {
    private Long dishId;
    private Integer quantity;
  }
}