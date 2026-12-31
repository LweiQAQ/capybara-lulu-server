package com.lulu.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "lulu.wechat")
public class WechatProperties {

  private String appId = "";
  private String appSecret = "";

  public boolean configured() {
    return appId != null && !appId.isEmpty() && appSecret != null && !appSecret.isEmpty();
  }
}