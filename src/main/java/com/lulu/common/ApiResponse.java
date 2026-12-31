package com.lulu.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 统一响应体 {code,message,data}，与小程序 src/api/request.ts 约定一致。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

  private int code;
  private String message;
  private T data;

  public static <T> ApiResponse<T> ok(T data) {
    return new ApiResponse<T>(200, "ok", data);
  }

  public static <T> ApiResponse<T> fail(int code, String message) {
    return new ApiResponse<T>(code, message, null);
  }
}