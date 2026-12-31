package com.lulu.controller;

import com.lulu.common.ApiResponse;
import com.lulu.entity.Dish;
import com.lulu.security.UserContext;
import com.lulu.service.DishService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class DishController {

  private final DishService dishService;

  @GetMapping("/dishes")
  public ApiResponse<List<Dish>> list(@RequestParam(value = "enable", required = false) Boolean enable) {
    return ApiResponse.ok(dishService.list(enable));
  }

  @PostMapping("/dishes")
  public ApiResponse<Dish> create(@RequestBody Dish dish) {
    UserContext.requireAdmin();
    return ApiResponse.ok(dishService.create(dish));
  }

  @PutMapping("/dishes/{id}")
  public ApiResponse<Dish> update(@PathVariable("id") Long id, @RequestBody Dish dish) {
    UserContext.requireAdmin();
    return ApiResponse.ok(dishService.update(id, dish));
  }

  @DeleteMapping("/dishes/{id}")
  public ApiResponse<Void> remove(@PathVariable("id") Long id) {
    UserContext.requireAdmin();
    dishService.remove(id);
    return ApiResponse.ok(null);
  }

  @PutMapping("/dishes/{id}/enable")
  public ApiResponse<Void> updateEnable(@PathVariable("id") Long id, @RequestBody Map<String, Object> body) {
    UserContext.requireAdmin();
    Object enable = body == null ? null : body.get("enable");
    dishService.updateEnable(id, enable == null ? null : Boolean.valueOf(String.valueOf(enable)));
    return ApiResponse.ok(null);
  }
}