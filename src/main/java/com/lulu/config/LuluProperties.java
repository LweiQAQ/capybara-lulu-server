package com.lulu.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "lulu")
public class LuluProperties {

  /** 该 openid 对应的用户自动授予管理员。 */
  private String adminOpenid = "lulu-admin";
}