package com.lulu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("order_info")
public class OrderInfo {

  @TableId(type = IdType.ASSIGN_ID)
  private Long id;

  /** 所属家庭组。 */
  private Long groupId;

  private String nickname;
  private String userId;

  /** wait / confirm / finish */
  private String status;

  private String message;
  private LocalDateTime createdAt;
}