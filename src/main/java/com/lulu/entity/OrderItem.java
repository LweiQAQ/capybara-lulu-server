package com.lulu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("order_item")
public class OrderItem {

  @TableId(type = IdType.AUTO)
  private Long id;

  private Long orderId;
  private Long dishId;
  private String name;
  private Integer minutes;
  private Integer quantity;
}