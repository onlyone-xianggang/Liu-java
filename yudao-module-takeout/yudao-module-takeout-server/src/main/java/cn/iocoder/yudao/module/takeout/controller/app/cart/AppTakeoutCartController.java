package cn.iocoder.yudao.module.takeout.controller.app.cart;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.app.cart.vo.*;
import cn.iocoder.yudao.module.takeout.dal.dataobject.cart.CartDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.dish.DishDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lunchbox.LunchBoxDO;
import cn.iocoder.yudao.module.takeout.service.cart.CartService;
import cn.iocoder.yudao.module.takeout.service.dish.DishService;
import cn.iocoder.yudao.module.takeout.service.inventory.DishInventoryService;
import cn.iocoder.yudao.module.takeout.service.lunchbox.LunchBoxService;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import cn.iocoder.yudao.module.takeout.service.deliveryslot.DeliverySlotService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 外卖购物车")
@RestController
@RequestMapping("/takeout/cart")
@Validated
@Slf4j
public class AppTakeoutCartController {

    @Resource
    private CartService cartService;
    @Resource
    private DishService dishService;
    @Resource
    private DishInventoryService dishInventoryService;
    @Resource
    private MerchantService merchantService;
    @Resource
    private LunchBoxService lunchBoxService;
    @Resource
    private DeliverySlotService deliverySlotService;

    @PostMapping("/add")
    @Operation(summary = "添加商品到购物车")
    public CommonResult<Boolean> addCart(@Valid @RequestBody AppCartAddReqVO addReqVO) {
        Long userId = getLoginUserId();
        DishDO dish = dishService.getDish(addReqVO.getDishId());
        if (dish == null || dish.getStatus() == null || dish.getStatus() != 1) {
            return success(false);
        }
        LocalDate today = addReqVO.getExpectedDate() != null ? addReqVO.getExpectedDate() : LocalDate.now();
        boolean available = dishInventoryService.checkStockAvailable(
                dish.getMerchantId(), addReqVO.getDishId(), null, today,
                addReqVO.getTimeSlot(), addReqVO.getCount());
        if (!available) {
            return success(false);
        }
        cartService.addCart(userId, addReqVO.getMerchantId(), addReqVO.getLunchBoxId(), addReqVO.getDishId(),
                addReqVO.getCount(), addReqVO.getSpecType());
        return success(true);
    }

    @PutMapping("/update-count")
    @Operation(summary = "更新购物车商品数量")
    public CommonResult<Boolean> updateCartCount(@Valid @RequestBody AppCartUpdateCountReqVO updateReqVO) {
        cartService.updateCartQuantity(getLoginUserId(), updateReqVO.getId(), updateReqVO.getCount());
        return success(true);
    }

    @PutMapping("/update-selected")
    @Operation(summary = "更新购物车商品选中状态")
    public CommonResult<Boolean> updateCartSelected(@Valid @RequestBody AppCartUpdateSelectedReqVO updateReqVO) {
        cartService.updateCartSelected(getLoginUserId(), updateReqVO.getIds(), updateReqVO.getSelected());
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除购物车商品")
    public CommonResult<Boolean> deleteCart(@RequestParam("ids") List<Long> ids) {
        cartService.deleteCart(getLoginUserId(), ids);
        return success(true);
    }

    @GetMapping("/get-count")
    @Operation(summary = "获得购物车商品数量")
    public CommonResult<Integer> getCartCount() {
        return success(cartService.getCartCount(getLoginUserId()));
    }

    @GetMapping("/list")
    @Operation(summary = "获得购物车列表")
    public CommonResult<AppCartListRespVO> getCartList() {
        Long userId = getLoginUserId();
        List<CartDO> cartList = cartService.getCartList(userId);
        AppCartListRespVO respVO = new AppCartListRespVO();
        if (cartList.isEmpty()) {
            respVO.setValidList(Collections.emptyList());
            respVO.setInvalidList(Collections.emptyList());
            return success(respVO);
        }
        List<AppCartRespVO> validList = new ArrayList<>();
        List<AppCartRespVO> invalidList = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (CartDO cart : cartList) {
            AppCartRespVO cartVO = toCartRespVO(cart);
            DishDO dish = dishService.getDish(cart.getDishId());
            if (dish == null || dish.getStatus() == null || dish.getStatus() != 1) {
                invalidList.add(cartVO);
                continue;
            }
            boolean available = dishInventoryService.checkStockAvailable(
                    cart.getMerchantId(), cart.getDishId(), null, today, 1, cart.getQuantity());
            cartVO.setInStock(available);
            if (available) {
                validList.add(cartVO);
            } else {
                invalidList.add(cartVO);
            }
        }
        respVO.setValidList(validList);
        respVO.setInvalidList(invalidList);
        return success(respVO);
    }

    @PostMapping("/settlement")
    @Operation(summary = "购物车结算")
    public CommonResult<AppCartSettlementRespVO> settlementCart(@Valid @RequestBody AppCartSettlementReqVO settlementReqVO) {
        Long userId = getLoginUserId();
        List<CartDO> selectedItems = cartService.getCartList(userId).stream()
                .filter(item -> settlementReqVO.getCartIds().contains(item.getId()))
                .filter(item -> item.getSelected() != null && item.getSelected() == 1)
                .toList();
        if (selectedItems.isEmpty()) {
            return success(null);
        }
        if (settlementReqVO.getTimeSlot() != null && settlementReqVO.getExpectedDate() != null) {
            deliverySlotService.validateSelected(settlementReqVO.getTimeSlot(), settlementReqVO.getExpectedDate());
        }
        AppCartSettlementRespVO respVO = new AppCartSettlementRespVO();
        Map<Long, List<CartDO>> merchantGroups = selectedItems.stream()
                .collect(Collectors.groupingBy(CartDO::getMerchantId));
        List<AppCartSettlementRespVO.MerchantGroup> merchantGroupList = new ArrayList<>();
        for (Map.Entry<Long, List<CartDO>> entry : merchantGroups.entrySet()) {
            Long merchantId = entry.getKey();
            AppCartSettlementRespVO.MerchantGroup group = new AppCartSettlementRespVO.MerchantGroup();
            group.setMerchantId(merchantId);
            var merchant = merchantService.getMerchant(merchantId);
            if (merchant != null) {
                group.setMerchantName(merchant.getName());
            }
            List<AppCartSettlementRespVO.CartItem> cartItems = entry.getValue().stream().map(item -> {
                DishDO dish = dishService.getDish(item.getDishId());
                AppCartSettlementRespVO.CartItem cartItem = new AppCartSettlementRespVO.CartItem();
                cartItem.setId(item.getId());
                cartItem.setDishId(item.getDishId());
                cartItem.setDishName(dish != null ? dish.getName() : "");
                if (dish != null && dish.getCoverImages() != null && !dish.getCoverImages().isEmpty()) {
                    cartItem.setCoverImage(dish.getCoverImages().get(0));
                }
                cartItem.setPrice(resolvePrice(dish, item.getSpecification()));
                cartItem.setCount(item.getQuantity());
                cartItem.setSubtotal(cartItem.getPrice() * cartItem.getCount());
                cartItem.setSpecType(item.getSpecification());
                return cartItem;
            }).toList();
            group.setItems(cartItems);
            int dishSubtotal = cartItems.stream().mapToInt(AppCartSettlementRespVO.CartItem::getSubtotal).sum();
            Long lunchBoxId = entry.getValue().get(0).getLunchBoxId();
            int boxPrice = 0;
            if (lunchBoxId != null && lunchBoxId > 0) {
                LunchBoxDO box = lunchBoxService.getLunchBox(lunchBoxId);
                if (box != null && box.getPrice() != null) {
                    boxPrice = box.getPrice();
                }
            }
            group.setSubtotal(dishSubtotal + boxPrice);
            group.setTotalPrice(group.getSubtotal());
            group.setDeliveryPrice(0);
            group.setCouponPrice(0);
            group.setPayPrice(group.getSubtotal());
            group.setTimeSlot(settlementReqVO.getTimeSlot());
            group.setExpectedDate(settlementReqVO.getExpectedDate());
            group.setRemark(settlementReqVO.getRemark());
            merchantGroupList.add(group);
        }
        respVO.setMerchantGroups(merchantGroupList);
        int totalPrice = merchantGroupList.stream().mapToInt(AppCartSettlementRespVO.MerchantGroup::getSubtotal).sum();
        respVO.setTotalPrice(totalPrice);
        respVO.setDiscountPrice(0);
        respVO.setDeliveryPrice(0);
        respVO.setPayPrice(totalPrice);
        return success(respVO);
    }

    @DeleteMapping("/clear")
    @Operation(summary = "清空购物车")
    public CommonResult<Boolean> clearCart() {
        cartService.clearCart(getLoginUserId());
        return success(true);
    }

    private AppCartRespVO toCartRespVO(CartDO cart) {
        AppCartRespVO vo = BeanUtils.toBean(cart, AppCartRespVO.class);
        vo.setCount(cart.getQuantity());
        vo.setSpecType(cart.getSpecification());
        vo.setSelected(cart.getSelected() != null && cart.getSelected() == 1);
        DishDO dish = dishService.getDish(cart.getDishId());
        if (dish != null) {
            vo.setDishName(dish.getName());
            if (dish.getCoverImages() != null && !dish.getCoverImages().isEmpty()) {
                vo.setCoverImage(dish.getCoverImages().get(0));
            }
            Integer linePrice = resolvePrice(dish, cart.getSpecification());
            vo.setFramePrice(linePrice);
            vo.setPrice(linePrice);
        }
        return vo;
    }

    private Integer resolvePrice(DishDO dish, String specification) {
        if (dish == null) {
            return 0;
        }
        if (dish.getProductType() != null && dish.getProductType() == 2) {
            return firstPrice(dish.getFramePrice(), dish.getUnitPrice(), dish.getBeveragePrice());
        }
        if ("small".equals(specification)) {
            return firstPrice(dish.getSmallPortionPrice(), dish.getFramePrice());
        }
        if ("standard".equals(specification)) {
            return firstPrice(dish.getStandardPrice(), dish.getFramePrice());
        }
        return firstPrice(dish.getFramePrice(), dish.getStandardPrice(), dish.getSmallPortionPrice());
    }

    /** 取第一个大于 0 的价格；都没有则返回 0 */
    private Integer firstPrice(Integer... prices) {
        if (prices == null) {
            return 0;
        }
        for (Integer price : prices) {
            if (price != null && price > 0) {
                return price;
            }
        }
        return 0;
    }

}
