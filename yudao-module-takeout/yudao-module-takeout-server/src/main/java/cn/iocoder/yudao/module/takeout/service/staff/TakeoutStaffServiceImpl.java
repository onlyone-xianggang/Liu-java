package cn.iocoder.yudao.module.takeout.service.staff;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.takeout.controller.app.staff.vo.AppStaffMealTicketRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.staff.vo.AppStaffOrderRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.staff.vo.AppStaffProcurementStatRespVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.deliverypoint.DeliveryPointDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.dish.DishDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantCuisineDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderItemDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.order.OrderItemMapper;
import cn.iocoder.yudao.module.takeout.dal.mysql.order.OrderMapper;
import cn.iocoder.yudao.module.takeout.enums.TakeoutOrderStatusEnum;
import cn.iocoder.yudao.module.takeout.framework.staff.TakeoutMemberTypeHelper;
import cn.iocoder.yudao.module.takeout.service.deliverypoint.DeliveryPointService;
import cn.iocoder.yudao.module.takeout.service.dish.DishService;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantCuisineService;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import cn.iocoder.yudao.module.takeout.service.order.OrderService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.ORDER_NOT_BELONG_MERCHANT;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.ORDER_NOT_EXISTS;

@Service
@Validated
public class TakeoutStaffServiceImpl implements TakeoutStaffService {

  private static final List<Integer> ACTIVE_STATUSES = List.of(1, 2, 3, 4);

  @Resource
  private TakeoutMemberTypeHelper memberTypeHelper;
  @Resource
  private OrderMapper orderMapper;
  @Resource
  private OrderItemMapper orderItemMapper;
  @Resource
  private OrderService orderService;
  @Resource
  private DeliveryPointService deliveryPointService;
  @Resource
  private DishService dishService;
  @Resource
  private MerchantCuisineService merchantCuisineService;
  @Resource
  private MerchantService merchantService;

  @Override
  public List<AppStaffOrderRespVO> getStaffOrderList(Long userId, Long merchantId, Integer status) {
    memberTypeHelper.requireStaff(userId);
    validateStaffMerchantAccess(userId, merchantId);
    List<OrderDO> orders = orderMapper.selectList(new cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX<OrderDO>()
        .eq(OrderDO::getMerchantId, merchantId)
        .eqIfPresent(OrderDO::getStatus, status)
        .orderByDesc(OrderDO::getId));
    return orders.stream().map(this::buildStaffOrder).collect(Collectors.toList());
  }

  @Override
  public void releaseMeal(Long userId, Long orderId) {
    memberTypeHelper.requireOwner(userId);
    OrderDO order = orderService.getOrder(orderId);
    if (order == null) {
      throw exception(ORDER_NOT_EXISTS);
    }
    merchantService.validateMerchantOwner(order.getMerchantId(), userId);
    orderService.finishPreparing(orderId);
  }

  @Override
  public void markDelivered(Long userId, Long orderId) {
    memberTypeHelper.requireCourier(userId);
    OrderDO order = orderService.getOrder(orderId);
    if (order == null) {
      throw exception(ORDER_NOT_EXISTS);
    }
    // 配送员操作按订单所属商家隔离（当前无 courier-merchant 绑定表）
    validateStaffMerchantAccess(userId, order.getMerchantId());
    orderService.confirmDelivered(orderId);
  }

  @Override
  public AppStaffOrderRespVO getOrderByPickupCode(Long userId, Long merchantId, String pickupCode) {
    memberTypeHelper.requireStaff(userId);
    validateStaffMerchantAccess(userId, merchantId);
    OrderDO order = orderService.getOrderByMerchantPickupCode(merchantId, pickupCode);
    return buildStaffOrder(order);
  }

  @Override
  public void markDeliveredByPickupCode(Long userId, Long merchantId, String pickupCode) {
    memberTypeHelper.requireCourier(userId);
    validateStaffMerchantAccess(userId, merchantId);
    orderService.pickUpOrderByMerchantPickupCode(merchantId, pickupCode);
  }

  @Override
  public List<AppStaffMealTicketRespVO> getMealTickets(Long userId, Long merchantId, LocalDate expectedDate, Integer mealType) {
    memberTypeHelper.requireOwner(userId);
    merchantService.validateMerchantOwner(merchantId, userId);
    List<OrderDO> orders = orderMapper.selectListByMerchantAndDateAndMeal(merchantId, expectedDate, mealType,
        List.of(TakeoutOrderStatusEnum.WAITING_PREP.getStatus()));
    Map<Long, MerchantCuisineDO> cuisineMap = merchantCuisineService.getMerchantCuisineListByMerchantId(merchantId).stream()
        .collect(Collectors.toMap(MerchantCuisineDO::getId, c -> c, (a, b) -> a));
    List<AppStaffMealTicketRespVO> tickets = new ArrayList<>();
    for (OrderDO order : orders) {
      List<OrderItemDO> items = orderItemMapper.selectListByOrderId(order.getId());
      Map<Long, List<OrderItemDO>> byCuisine = items.stream()
          .collect(Collectors.groupingBy(i -> i.getMerchantCuisineId() != null ? i.getMerchantCuisineId() : 0L));
      for (Map.Entry<Long, List<OrderItemDO>> entry : byCuisine.entrySet()) {
        AppStaffMealTicketRespVO ticket = new AppStaffMealTicketRespVO();
        ticket.setOrderId(order.getId());
        ticket.setOrderNo(order.getOrderNo());
        ticket.setPickupCode(order.getPickupCode());
        ticket.setPickupAddress(order.getPickupAddress());
        Long cuisineId = entry.getKey();
        ticket.setMerchantCuisineId(cuisineId > 0 ? cuisineId : null);
        MerchantCuisineDO cuisine = cuisineId > 0 ? cuisineMap.get(cuisineId) : null;
        if (cuisine != null) {
          ticket.setCuisineName(cuisine.getName());
          ticket.setCuisineSort(cuisine.getSortOrder());
        } else {
          ticket.setCuisineName("其他");
          ticket.setCuisineSort(9999);
        }
        ticket.setItems(entry.getValue().stream().map(i -> {
          AppStaffMealTicketRespVO.Item item = new AppStaffMealTicketRespVO.Item();
          item.setDishName(i.getDishName());
          item.setSpecification(i.getSpecification());
          item.setQuantity(i.getQuantity());
          return item;
        }).collect(Collectors.toList()));
        tickets.add(ticket);
      }
    }
    tickets.sort(Comparator
        .comparing((AppStaffMealTicketRespVO t) -> t.getCuisineSort() != null ? t.getCuisineSort() : 9999)
        .thenComparing(AppStaffMealTicketRespVO::getOrderNo));
    return tickets;
  }

  @Override
  public AppStaffProcurementStatRespVO getProcurementStats(Long userId, Long merchantId, LocalDate expectedDate, Integer mealType) {
    memberTypeHelper.requireOwner(userId);
    merchantService.validateMerchantOwner(merchantId, userId);
    List<OrderDO> orders = orderMapper.selectListByMerchantAndDateAndMeal(merchantId, expectedDate, mealType, ACTIVE_STATUSES);
    List<Long> orderIds = orders.stream().map(OrderDO::getId).collect(Collectors.toList());
    List<OrderItemDO> allItems = orderItemMapper.selectListByOrderIds(orderIds);
    Map<Long, MerchantCuisineDO> cuisineMap = merchantCuisineService.getMerchantCuisineListByMerchantId(merchantId).stream()
        .collect(Collectors.toMap(MerchantCuisineDO::getId, c -> c, (a, b) -> a));

    Map<Long, AppStaffProcurementStatRespVO.DishStat> dishStatMap = new LinkedHashMap<>();
    List<AppStaffProcurementStatRespVO.MaterialStat> materialList = new ArrayList<>();

    for (OrderItemDO item : allItems) {
      DishDO dish = dishService.getDish(item.getDishId());
      int gramPer = resolveMaterialGram(dish, item.getSpecification());
      int totalGram = gramPer * item.getQuantity();

      AppStaffProcurementStatRespVO.DishStat stat = dishStatMap.computeIfAbsent(item.getDishId(), id -> {
        AppStaffProcurementStatRespVO.DishStat s = new AppStaffProcurementStatRespVO.DishStat();
        s.setDishId(item.getDishId());
        s.setDishName(item.getDishName());
        s.setMerchantCuisineId(item.getMerchantCuisineId());
        if (item.getMerchantCuisineId() != null && cuisineMap.containsKey(item.getMerchantCuisineId())) {
          s.setCuisineName(cuisineMap.get(item.getMerchantCuisineId()).getName());
        }
        s.setTotalQuantity(0);
        s.setTotalMaterialGram(0);
        return s;
      });
      stat.setTotalQuantity(stat.getTotalQuantity() + item.getQuantity());
      stat.setTotalMaterialGram(stat.getTotalMaterialGram() + totalGram);

      AppStaffProcurementStatRespVO.MaterialStat m = new AppStaffProcurementStatRespVO.MaterialStat();
      m.setDishName(item.getDishName());
      m.setSpecification(StrUtil.blankToDefault(item.getSpecification(), "标准"));
      m.setQuantity(item.getQuantity());
      m.setMaterialGram(totalGram);
      materialList.add(m);
    }

    AppStaffProcurementStatRespVO resp = new AppStaffProcurementStatRespVO();
    resp.setDishStats(new ArrayList<>(dishStatMap.values()));
    resp.setMaterialSummary(materialList);
    return resp;
  }

  /**
   * 店主：必须拥有该店；配送员：暂允许操作任意营业店（后续可加绑定表）
   */
  private void validateStaffMerchantAccess(Long userId, Long merchantId) {
    if (merchantId == null) {
      throw exception(ORDER_NOT_BELONG_MERCHANT);
    }
    if (cn.iocoder.yudao.module.member.enums.MemberTypeEnum.isOwner(memberTypeHelper.getMemberType(userId))) {
      merchantService.validateMerchantOwner(merchantId, userId);
    }
  }

  private AppStaffOrderRespVO buildStaffOrder(OrderDO order) {
    AppStaffOrderRespVO vo = new AppStaffOrderRespVO();
    vo.setId(order.getId());
    vo.setOrderNo(order.getOrderNo());
    vo.setUserId(order.getUserId());
    vo.setPickupCode(order.getPickupCode());
    vo.setStatus(order.getStatus());
    vo.setStatusName(TakeoutOrderStatusEnum.getName(order.getStatus()));
    vo.setExpectedDate(order.getExpectedDate());
    vo.setMealType(order.getMealType());
    vo.setMealTypeName(order.getMealType() != null && order.getMealType() == 2 ? "晚餐" : "午餐");
    vo.setDeliveryPointId(order.getDeliveryPointId());
    vo.setPickupAddress(order.getPickupAddress());
    vo.setTotalAmount(order.getTotalAmount());
    vo.setNotes(order.getNotes());
    if (order.getDeliveryPointId() != null) {
      DeliveryPointDO point = deliveryPointService.getDeliveryPoint(order.getDeliveryPointId());
      if (point != null) {
        vo.setDeliveryPointName(point.getPointName());
      }
    }
    return vo;
  }

  static int resolveMaterialGram(DishDO dish, String specification) {
    if (dish == null) {
      return 0;
    }
    String spec = StrUtil.blankToDefault(specification, "").toLowerCase();
    if (spec.contains("一格") || spec.contains("frame")) {
      return dish.getFramePortion() != null ? dish.getFramePortion() : 0;
    }
    if (spec.contains("小") || spec.contains("small")) {
      return dish.getSmallPortion() != null ? dish.getSmallPortion() : 0;
    }
    return dish.getStandardPortion() != null ? dish.getStandardPortion() : 0;
  }

}
