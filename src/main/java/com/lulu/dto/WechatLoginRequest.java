package com.lulu.dto;

import lombok.Data;

@Data
public class WechatLoginRequest {

  private String code;
  private String nickname;
}