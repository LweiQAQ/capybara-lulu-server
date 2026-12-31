package com.lulu.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class OrderVO {

  @JsonSerialize(using = ToStringSerializer.class)
  private Long id;

  private String nickname;

  /** 毫秒时间戳，与小程序 Order.createdAt: number 对齐。 */
  private Long createdAt;

  private String status;
  private String message;
  private List<OrderItemVO> items = new ArrayList<OrderItemVO>();
}