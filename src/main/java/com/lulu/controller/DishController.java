package com.lulu.controller;

import com.lulu.common.ApiResponse;
import com.lulu.entity.Dish;
import com.lulu.security.CurrentUser;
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

  /** 组内成员可查看本组菜品。 */
  @GetMapping("/dishes")
  public ApiResponse<List<Dish>> list(@RequestParam(value = "enable", required = false) Boolean enable) {
    CurrentUser user = UserContext.requireMember();
    return ApiResponse.ok(dishService.list(user.getGroupId(), enable));
  }

  @PostMapping("/dishes")
  public ApiResponse<Dish> create(@RequestBody Dish dish) {
    CurrentUser user = UserContext.requireOwner();
    return ApiResponse.ok(dishService.create(user.getGroupId(), dish));
  }

  @PutMapping("/dishes/{id}")
  public ApiResponse<Dish> update(@PathVariable("id") Long id, @RequestBody Dish dish) {
    CurrentUser user = UserContext.requireOwner();
    return ApiResponse.ok(dishService.update(user.getGroupId(), id, dish));
  }

  @DeleteMapping("/dishes/{id}")
  public ApiResponse<Void> remove(@PathVariable("id") Long id) {
    CurrentUser user = UserContext.requireOwner();
    dishService.remove(user.getGroupId(), id);
    return ApiResponse.ok(null);
  }

  @PutMapping("/dishes/{id}/enable")
  public ApiResponse<Void> updateEnable(@PathVariable("id") Long id, @RequestBody Map<String, Object> body) {
    CurrentUser user = UserContext.requireOwner();
    Object enable = body == null ? null : body.get("enable");
    dishService.updateEnable(user.getGroupId(), id, enable == null ? null : Boolean.valueOf(String.valueOf(enable)));
    return ApiResponse.ok(null);
  }
}