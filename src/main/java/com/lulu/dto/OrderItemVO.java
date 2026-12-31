package com.lulu.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemVO {

  @JsonSerialize(using = ToStringSerializer.class)
  private Long dishId;

  private String name;
  private Integer minutes;
  private Integer quantity;
}