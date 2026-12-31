package com.lulu.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lulu.common.BizException;
import com.lulu.entity.Dish;
import com.lulu.mapper.DishMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/** 菜品读写：所有操作都以家庭组为边界（groupId 来自登录令牌）。 */
@Service
@RequiredArgsConstructor
public class DishService {

  private final DishMapper dishMapper;

  public List<Dish> list(Long groupId, Boolean enable) {
    LambdaQueryWrapper<Dish> wrapper = Wrappers.lambdaQuery();
    wrapper.eq(Dish::getGroupId, groupId);
    if (enable != null) {
      wrapper.eq(Dish::getEnable, enable);
    }
    wrapper.orderByAsc(Dish::getId);
    return dishMapper.selectList(wrapper);
  }

  public Dish get(Long groupId, Long id) {
    Dish dish = id == null ? null : dishMapper.selectById(id);
    if (dish == null || !groupId.equals(dish.getGroupId())) {
      throw BizException.notFound("菜品不存在");
    }
    return dish;
  }

  public Dish create(Long groupId, Dish dish) {
    dish.setId(null);
    dish.setGroupId(groupId);
    normalize(dish, true);
    dishMapper.insert(dish);
    return dishMapper.selectById(dish.getId());
  }

  /** 仅更新传入的非空字段（MyBatis-Plus 默认 NOT_NULL 策略）。 */
  public Dish update(Long groupId, Long id, Dish patch) {
    Dish current = get(groupId, id);
    patch.setId(id);
    patch.setGroupId(null);
    if (patch.getName() != null) {
      patch.setName(patch.getName().trim());
      if (patch.getName().isEmpty()) {
        throw BizException.badRequest("菜名不能为空");
      }
    }
    if (isEmptyPatch(patch)) {
      return current;
    }
    dishMapper.updateById(patch);
    return dishMapper.selectById(id);
  }

  private static boolean isEmptyPatch(Dish patch) {
    return patch.getName() == null && patch.getCategory() == null && patch.getMinutes() == null
        && patch.getNote() == null && patch.getImage() == null && patch.getEnable() == null
        && patch.getIcon() == null;
  }

  public void updateEnable(Long groupId, Long id, Boolean enable) {
    get(groupId, id);
    Dish patch = new Dish();
    patch.setId(id);
    patch.setEnable(enable == null ? Boolean.TRUE : enable);
    dishMapper.updateById(patch);
  }

  /** 删除菜品（订单明细保留名称快照，历史订单与统计不受影响）。 */
  public void remove(Long groupId, Long id) {
    get(groupId, id);
    dishMapper.deleteById(id);
  }

  private void normalize(Dish dish, boolean creating) {
    if (dish.getName() == null || dish.getName().trim().isEmpty()) {
      throw BizException.badRequest("菜名不能为空");
    }
    dish.setName(dish.getName().trim());
    if (dish.getMinutes() == null || dish.getMinutes() < 0) {
      dish.setMinutes(0);
    }
    if (dish.getEnable() == null) {
      dish.setEnable(Boolean.TRUE);
    }
    if (!StringUtils.hasText(dish.getIcon())) {
      dish.setIcon("dish");
    }
    if (dish.getNote() == null) {
      dish.setNote("");
    }
    if (dish.getImage() == null) {
      dish.setImage("");
    }
    if (!StringUtils.hasText(dish.getCategory())) {
      dish.setCategory("");
    }
  }
}