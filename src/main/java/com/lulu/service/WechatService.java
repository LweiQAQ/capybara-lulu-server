package com.lulu.service;

import com.lulu.common.BizException;
import com.lulu.config.WechatProperties;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/** 微信小程序 jscode2session 封装。 */
@Service
@RequiredArgsConstructor
public class WechatService {

  private static final String URL =
      "https://api.weixin.qq.com/sns/jscode2session?appid={appid}&secret={secret}"
          + "&js_code={code}&grant_type=authorization_code";

  private final WechatProperties properties;
  private final RestTemplate restTemplate = new RestTemplate();

  public String code2session(String code) {
    if (!properties.configured()) {
      throw BizException.badRequest("未配置微信 AppID/AppSecret，请改用 /auth/dev-login 联调");
    }
    if (!StringUtils.hasText(code)) {
      throw BizException.badRequest("缺少 code");
    }
    Map<?, ?> body;
    try {
      body = restTemplate.getForObject(URL, Map.class, properties.getAppId(),
          properties.getAppSecret(), code);
    } catch (RestClientException e) {
      throw new BizException(502, "调用微信接口失败: " + e.getMessage());
    }
    Object openid = body == null ? null : body.get("openid");
    if (openid == null) {
      Object errmsg = body == null ? null : body.get("errmsg");
      throw BizException.badRequest("微信登录失败: " + (errmsg == null ? "未知错误" : errmsg));
    }
    return String.valueOf(openid);
  }
}