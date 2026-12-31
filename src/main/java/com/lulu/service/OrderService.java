package com.lulu.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lulu.common.BizException;
import com.lulu.dto.CreateOrderRequest;
import com.lulu.dto.DishRank;
import com.lulu.dto.OrderCreatedVO;
import com.lulu.dto.OrderItemVO;
import com.lulu.dto.OrderVO;
import com.lulu.entity.Dish;
import com.lulu.entity.OrderInfo;
import com.lulu.entity.OrderItem;
import com.lulu.mapper.DishMapper;
import com.lulu.mapper.OrderInfoMapper;
import com.lulu.mapper.OrderItemMapper;
import com.lulu.mapper.StatsMapper;
import com.lulu.security.CurrentUser;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class OrderService {

  private static final int MAX_MESSAGE_LENGTH = 80;

  private final OrderInfoMapper orderInfoMapper;
  private final OrderItemMapper orderItemMapper;
  private final DishMapper dishMapper;
  private final StatsMapper statsMapper;

  public List<OrderVO> list(String status) {
    LambdaQueryWrapper<OrderInfo> wrapper = Wrappers.lambdaQuery();
    if (StringUtils.hasText(status)) {
      wrapper.eq(OrderInfo::getStatus, status);
    }
    wrapper.orderByDesc(OrderInfo::getCreatedAt);
    return toVOList(orderInfoMapper.selectList(wrapper));
  }

  public List<OrderVO> history(String month) {
    LambdaQueryWrapper<OrderInfo> wrapper = Wrappers.lambdaQuery();
    wrapper.eq(OrderInfo::getStatus, "finish");
    if (StringUtils.hasText(month)) {
      YearMonth yearMonth;
      try {
        yearMonth = YearMonth.parse(month);
      } catch (DateTimeParseException e) {
        throw BizException.badRequest("month 格式应为 yyyy-MM");
      }
      wrapper.ge(OrderInfo::getCreatedAt, yearMonth.atDay(1).atStartOfDay());
      wrapper.lt(OrderInfo::getCreatedAt, yearMonth.plusMonths(1).atDay(1).atStartOfDay());
    }
    wrapper.orderByDesc(OrderInfo::getCreatedAt);
    return toVOList(orderInfoMapper.selectList(wrapper));
  }

  public OrderVO detail(Long id) {
    OrderInfo order = orderInfoMapper.selectById(id);
    if (order == null) {
      throw BizException.notFound("订单不存在");
    }
    return toVO(order, orderItemMapper.selectList(
        Wrappers.<OrderItem>lambdaQuery().eq(OrderItem::getOrderId, id)));
  }

  @Transactional(rollbackFor = Exception.class)
  public OrderCreatedVO create(CreateOrderRequest request, CurrentUser user) {
    List<OrderItem> items = new ArrayList<OrderItem>();
    if (request.getItems() != null) {
      for (CreateOrderRequest.Item raw : request.getItems()) {
        if (raw == null || raw.getDishId() == null || raw.getQuantity() == null || raw.getQuantity() <= 0) {
          continue;
        }
        Dish dish = dishMapper.selectById(raw.getDishId());
        if (dish == null || !Boolean.TRUE.equals(dish.getEnable())) {
          throw BizException.badRequest("菜品不存在或已下架: " + raw.getDishId());
        }
        OrderItem item = new OrderItem();
        item.setDishId(dish.getId());
        item.setName(dish.getName());
        item.setMinutes(dish.getMinutes() == null ? 0 : dish.getMinutes());
        item.setQuantity(raw.getQuantity());
        items.add(item);
      }
    }
    if (items.isEmpty()) {
      throw BizException.badRequest("请先选择菜品");
    }

    OrderInfo order = new OrderInfo();
    order.setNickname(user.getNickname());
    order.setUserId(user.getId());
    order.setStatus("wait");
    order.setMessage(limit(request.getMessage()));
    order.setCreatedAt(LocalDateTime.now());
    orderInfoMapper.insert(order);

    for (OrderItem item : items) {
      item.setOrderId(order.getId());
      orderItemMapper.insert(item);
    }
    return new OrderCreatedVO(String.valueOf(order.getId()), order.getStatus());
  }

  public void transition(Long id, String target, String from) {
    OrderInfo order = orderInfoMapper.selectById(id);
    if (order == null) {
      throw BizException.notFound("订单不存在");
    }
    if (!from.equals(order.getStatus())) {
      throw BizException.badRequest("当前状态不可流转到 " + target);
    }
    OrderInfo patch = new OrderInfo();
    patch.setId(id);
    patch.setStatus(target);
    orderInfoMapper.updateById(patch);
  }

  private List<OrderVO> toVOList(List<OrderInfo> orders) {
    List<OrderVO> result = new ArrayList<OrderVO>();
    if (orders.isEmpty()) {
      return result;
    }
    List<Long> ids = new ArrayList<Long>();
    for (OrderInfo order : orders) {
      ids.add(order.getId());
    }
    Map<Long, List<OrderItem>> grouped = new LinkedHashMap<Long, List<OrderItem>>();
    for (OrderItem item : orderItemMapper.selectList(
        Wrappers.<OrderItem>lambdaQuery().in(OrderItem::getOrderId, ids))) {
      List<OrderItem> bucket = grouped.get(item.getOrderId());
      if (bucket == null) {
        bucket = new ArrayList<OrderItem>();
        grouped.put(item.getOrderId(), bucket);
      }
      bucket.add(item);
    }
    for (OrderInfo order : orders) {
      List<OrderItem> items = grouped.get(order.getId());
      result.add(toVO(order, items == null ? Collections.<OrderItem>emptyList() : items));
    }
    return result;
  }

  private OrderVO toVO(OrderInfo order, List<OrderItem> items) {
    OrderVO vo = new OrderVO();
    vo.setId(order.getId());
    vo.setNickname(order.getNickname());
    vo.setStatus(order.getStatus());
    vo.setMessage(order.getMessage());
    vo.setCreatedAt(toMillis(order.getCreatedAt()));
    List<OrderItemVO> itemVOs = new ArrayList<OrderItemVO>();
    for (OrderItem item : items) {
      itemVOs.add(new OrderItemVO(item.getDishId(), item.getName(), item.getMinutes(), item.getQuantity()));
    }
    vo.setItems(itemVOs);
    return vo;
  }

  /** 统计概览：总订单数、已完成数、菜品热度排行。 */
  public Map<String, Object> summary() {
    long total = orderInfoMapper.selectCount(Wrappers.<OrderInfo>lambdaQuery());
    long finished = orderInfoMapper.selectCount(
        Wrappers.<OrderInfo>lambdaQuery().eq(OrderInfo::getStatus, "finish"));

    List<Map<String, Object>> ranking = new ArrayList<Map<String, Object>>();
    for (DishRank row : statsMapper.rankingOfFinished()) {
      Map<String, Object> item = new LinkedHashMap<String, Object>();
      item.put("name", row.getName());
      item.put("n", row.getN());
      ranking.add(item);
    }

    Map<String, Object> result = new LinkedHashMap<String, Object>();
    result.put("totalOrders", total);
    result.put("finishedOrders", finished);
    result.put("ranking", ranking);
    return result;
  }

  private static String limit(String message) {
    if (message == null) {
      return "";
    }
    return message.length() > MAX_MESSAGE_LENGTH ? message.substring(0, MAX_MESSAGE_LENGTH) : message;
  }

  private static Long toMillis(LocalDateTime time) {
    return time == null ? null : time.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
  }
}