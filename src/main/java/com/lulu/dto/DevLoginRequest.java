package com.lulu.dto;

import lombok.Data;

@Data
public class DevLoginRequest {

  private String role = "user";
  private String nickname;
}