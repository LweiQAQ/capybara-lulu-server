package com.lulu.common;

import lombok.Getter;

/** 业务异常：code 同时作为响应体 code 与 HTTP 状态码。 */
@Getter
public class BizException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  private final int code;

  public BizException(int code, String message) {
    super(message);
    this.code = code;
  }

  public static BizException badRequest(String message) {
    return new BizException(400, message);
  }

  public static BizException unauthorized(String message) {
    return new BizException(401, message);
  }

  public static BizException forbidden(String message) {
    return new BizException(403, message);
  }

  public static BizException notFound(String message) {
    return new BizException(404, message);
  }
}