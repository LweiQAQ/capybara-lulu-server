package com.lulu.controller;

import com.lulu.common.ApiResponse;
import com.lulu.security.CurrentUser;
import com.lulu.security.UserContext;
import com.lulu.service.OrderService;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MetaController {

  private final OrderService orderService;

  @GetMapping("/categories")
  public ApiResponse<List<String>> categories() {
    return ApiResponse.ok(Arrays.asList("潮汕菜", "家常菜", "汤", "主食", "小吃", "饮品"));
  }

  @GetMapping("/health")
  public ApiResponse<Map<String, Object>> health() {
    Map<String, Object> result = new LinkedHashMap<String, Object>();
    result.put("status", "UP");
    result.put("time", System.currentTimeMillis());
    return ApiResponse.ok(result);
  }

  @GetMapping("/stats/summary")
  public ApiResponse<Map<String, Object>> summary() {
    CurrentUser user = UserContext.requireOwner();
    return ApiResponse.ok(orderService.summary(user.getGroupId()));
  }
}