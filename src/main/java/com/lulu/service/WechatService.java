package com.lulu.service;

import com.lulu.common.BizException;
import com.lulu.config.WechatProperties;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/** 微信小程序封装：登录 code2session + 订阅消息发送。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatService {

  private static final String SESSION_URL =
      "https://api.weixin.qq.com/sns/jscode2session?appid={appid}&secret={secret}"
          + "&js_code={code}&grant_type=authorization_code";

  private static final String TOKEN_URL =
      "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid={appid}&secret={secret}";

  private static final String SEND_URL =
      "https://api.weixin.qq.com/cgi-bin/message/subscribe/send?access_token={token}";

  private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

  private final WechatProperties properties;
  private final RestTemplate restTemplate = buildRestTemplate();

  /**
   * 微信接口返回的 JSON 报文 Content-Type 常为 text/plain，而默认的 Jackson 转换器只支持
   * application/json，会抛 "no suitable HttpMessageConverter found"。这里扩展其支持的媒体类型。
   */
  private static RestTemplate buildRestTemplate() {
    RestTemplate template = new RestTemplate();
    MappingJackson2HttpMessageConverter jsonConverter = new MappingJackson2HttpMessageConverter();
    jsonConverter.setSupportedMediaTypes(
        Arrays.asList(MediaType.APPLICATION_JSON, MediaType.TEXT_PLAIN, MediaType.TEXT_HTML));
    List<HttpMessageConverter<?>> converters = template.getMessageConverters();
    converters.removeIf(converter -> converter instanceof MappingJackson2HttpMessageConverter);
    converters.add(jsonConverter);
    return template;
  }

  private volatile String cachedToken;
  private volatile long cachedTokenExpireAt;

  public String code2session(String code) {
    if (!properties.configured()) {
      throw BizException.badRequest("未配置微信 AppID/AppSecret，请改用 /auth/dev-login 联调");
    }
    if (!StringUtils.hasText(code)) {
      throw BizException.badRequest("缺少 code");
    }
    Map<?, ?> body;
    try {
      body = restTemplate.getForObject(SESSION_URL, Map.class, properties.getAppId(),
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

  /** 订单提醒：向组长推送订阅消息。失败只记录日志，不影响下单。 */
  public void sendOrderNotice(String openid, String groupName, String dishSummary, String nickname,
                              Long orderId) {
    if (!properties.notifyConfigured() || !StringUtils.hasText(openid)) {
      return;
    }
    try {
      Map<String, Object> data = new LinkedHashMap<String, Object>();
      data.put("thing1", field(clip(groupName, 20)));
      data.put("thing2", field(clip(dishSummary, 20)));
      data.put("thing3", field(clip(nickname, 20)));
      data.put("time4", field(LocalDateTime.now().format(TIME_FMT)));

      Map<String, Object> body = new LinkedHashMap<String, Object>();
      body.put("touser", openid);
      body.put("template_id", properties.getOrderTemplateId());
      body.put("page", "pages/order/detail?id=" + orderId);
      body.put("miniprogram_state", properties.getMiniprogramState());
      body.put("lang", "zh_CN");
      body.put("data", data);

      @SuppressWarnings("unchecked")
      Map<String, Object> result = restTemplate.postForObject(SEND_URL, body, Map.class,
          accessToken());
      if (result != null && result.get("errcode") != null && !"0".equals(String.valueOf(result.get("errcode"))) && !Integer.valueOf(0).equals(result.get("errcode"))) {
        log.warn("订阅消息发送失败: {}", result);
      }
    } catch (Exception e) {
      log.warn("订阅消息发送异常: {}", e.getMessage());
    }
  }

  private Map<String, Object> field(String value) {
    Map<String, Object> item = new LinkedHashMap<String, Object>();
    item.put("value", value == null ? "" : value);
    return item;
  }

  private static String clip(String value, int max) {
    if (value == null) {
      return "";
    }
    return value.length() > max ? value.substring(0, max) : value;
  }

  private synchronized String accessToken() {
    long now = System.currentTimeMillis();
    if (cachedToken != null && now < cachedTokenExpireAt) {
      return cachedToken;
    }
    @SuppressWarnings("unchecked")
    Map<String, Object> body = restTemplate.getForObject(TOKEN_URL, Map.class,
        properties.getAppId(), properties.getAppSecret());
    Object token = body == null ? null : body.get("access_token");
    if (token == null) {
      throw new BizException(502, "获取微信 access_token 失败: " + (body == null ? "无响应" : body));
    }
    cachedToken = String.valueOf(token);
    cachedTokenExpireAt = now + 7000L * 1000L;
    return cachedToken;
  }
}