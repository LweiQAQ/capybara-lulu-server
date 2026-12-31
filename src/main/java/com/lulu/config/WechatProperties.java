package com.lulu.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "lulu.wechat")
public class WechatProperties {

  private String appId = "";
  private String appSecret = "";

  /** 订单通知（订阅消息）模板 ID，未配置则不发送通知。 */
  private String orderTemplateId = "";

  /** 订阅消息跳转的小程序版本：developer / trial / formal。 */
  private String miniprogramState = "developer";

  public boolean configured() {
    return appId != null && !appId.isEmpty() && appSecret != null && !appSecret.isEmpty();
  }

  public boolean notifyConfigured() {
    return configured() && orderTemplateId != null && !orderTemplateId.isEmpty();
  }
}