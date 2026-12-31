package com.lulu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
@TableName("dish")
public class Dish {

  /** 序列化成字符串，与小程序端 Dish.id: string 对齐。 */
  @TableId(type = IdType.ASSIGN_ID)
  @JsonSerialize(using = ToStringSerializer.class)
  private Long id;

  /** 所属家庭组。 */
  private Long groupId;

  private String name;
  private String category;
  private Integer minutes;
  private String note;
  private String image;
  private Boolean enable;
  private String icon;
}