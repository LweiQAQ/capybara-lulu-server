package com.lulu.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "lulu.jwt")
public class JwtProperties {

  /** HMAC-SHA256 密钥，长度至少 32 个字符。 */
  private String secret = "lulu-please-change-this-secret-key-32bytes-min";

  /** 令牌有效期（秒），默认 30 天。 */
  private long ttlSeconds = 2592000L;
}