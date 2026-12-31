package com.lulu.controller;

import com.lulu.common.ApiResponse;
import com.lulu.dto.CreateOrderRequest;
import com.lulu.dto.OrderCreatedVO;
import com.lulu.dto.OrderVO;
import com.lulu.security.CurrentUser;
import com.lulu.security.UserContext;
import com.lulu.service.OrderService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class OrderController {

  private final OrderService orderService;

  /** 注意：具体路径 /orders/history 优先于 /orders/{id} 匹配。 */
  @GetMapping("/orders/history")
  public ApiResponse<List<OrderVO>> history(@RequestParam(value = "month", required = false) String month) {
    CurrentUser user = UserContext.requireMember();
    return ApiResponse.ok(orderService.history(user.getGroupId(), month));
  }

  @GetMapping("/orders")
  public ApiResponse<List<OrderVO>> list(@RequestParam(value = "status", required = false) String status) {
    CurrentUser user = UserContext.requireMember();
    return ApiResponse.ok(orderService.list(user.getGroupId(), status));
  }

  @PostMapping("/orders")
  public ApiResponse<OrderCreatedVO> create(@RequestBody CreateOrderRequest request) {
    CurrentUser user = UserContext.requireMember();
    return ApiResponse.ok(orderService.create(user.getGroupId(), request, user));
  }

  @GetMapping("/orders/{id}")
  public ApiResponse<OrderVO> detail(@PathVariable("id") Long id) {
    CurrentUser user = UserContext.requireMember();
    return ApiResponse.ok(orderService.detail(user.getGroupId(), id));
  }

  @PutMapping("/orders/{id}/confirm")
  public ApiResponse<Void> confirm(@PathVariable("id") Long id) {
    CurrentUser user = UserContext.requireOwner();
    orderService.transition(user.getGroupId(), id, "confirm", "wait");
    return ApiResponse.ok(null);
  }

  @PutMapping("/orders/{id}/finish")
  public ApiResponse<Void> finish(@PathVariable("id") Long id) {
    CurrentUser user = UserContext.requireOwner();
    orderService.transition(user.getGroupId(), id, "finish", "confirm");
    return ApiResponse.ok(null);
  }
}