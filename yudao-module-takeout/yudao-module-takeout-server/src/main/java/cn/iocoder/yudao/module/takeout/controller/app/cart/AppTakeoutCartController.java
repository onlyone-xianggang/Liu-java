package cn.iocoder.yudao.module.takeout.controller.app.cart;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.app.cart.vo.*;
import cn.iocoder.yudao.module.takeout.service.dish.DishService;
import cn.iocoder.yudao.module.takeout.service.inventory.DishInventoryService;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 外卖购物车")
@RestController
@RequestMapping("/takeout/cart")
@Validated
@Slf4j
public class AppTakeoutCartController {

    @Resource
    private DishService dishService;

    @Resource
    private DishInventoryService dishInventoryService;

    @Resource
    private MerchantService merchantService;

    // 模拟购物车存储（实际应用中应该使用 Redis 或数据库）
    private static final Map<Long, Map<String, AppCartItem>> USER_CART_MAP = new ConcurrentHashMap<>();

    @PostMapping("/add")
    @Operation(summary = "添加商品到购物车")
    public CommonResult<Boolean> addCart(@Valid @RequestBody AppCartAddReqVO addReqVO) {
        Long userId = getLoginUserId();
        
        // 验证菜品是否存在且可用
        var dish = dishService.getDish(addReqVO.getDishId());
        if (dish == null || dish.getStatus() != 1) {
            return success(false);
        }
        
        // 检查库存
        LocalDate today = LocalDate.now();
        boolean available = dishInventoryService.checkStockAvailable(
                dish.getMerchantId(), addReqVO.getDishId(), null, today, 
                addReqVO.getTimeSlot(), addReqVO.getCount());
        
        if (!available) {
            return success(false);
        }
        
        // 添加到购物车
        Map<String, AppCartItem> userCart = USER_CART_MAP.computeIfAbsent(userId, k -> new ConcurrentHashMap<>());
        String cartKey = generateCartKey(addReqVO.getMerchantId(), addReqVO.getDishId(), 
                addReqVO.getSpecType(), addReqVO.getTimeSlot(), addReqVO.getExpectedDate());
        
        AppCartItem existingItem = userCart.get(cartKey);
        if (existingItem != null) {
            // 更新数量
            existingItem.setCount(existingItem.getCount() + addReqVO.getCount());
            existingItem.setUpdateTime(new Date());
        } else {
            // 新增商品
            AppCartItem cartItem = new AppCartItem();
            cartItem.setId(System.currentTimeMillis()); // 生成临时ID
            cartItem.setUserId(userId);
            cartItem.setMerchantId(addReqVO.getMerchantId());
            cartItem.setDishId(addReqVO.getDishId());
            cartItem.setDishName(dish.getName());
            // 设置封面图片（取第一张图片）
            if (dish.getCoverImages() != null && !dish.getCoverImages().isEmpty()) {
                cartItem.setCoverImage(dish.getCoverImages().get(0));
            } else {
                cartItem.setCoverImage("");
            }
            cartItem.setCount(addReqVO.getCount());
            cartItem.setPrice(addReqVO.getPrice());
            cartItem.setSpecType(addReqVO.getSpecType());
            cartItem.setTimeSlot(addReqVO.getTimeSlot());
            cartItem.setExpectedDate(addReqVO.getExpectedDate());
            cartItem.setRemark(addReqVO.getRemark());
            cartItem.setSelected(true);
            cartItem.setCreateTime(new Date());
            cartItem.setUpdateTime(new Date());
            
            userCart.put(cartKey, cartItem);
        }
        
        return success(true);
    }

    @PutMapping("/update-count")
    @Operation(summary = "更新购物车商品数量")
    public CommonResult<Boolean> updateCartCount(@Valid @RequestBody AppCartUpdateCountReqVO updateReqVO) {
        Long userId = getLoginUserId();
        
        Map<String, AppCartItem> userCart = USER_CART_MAP.get(userId);
        if (userCart == null) {
            return success(false);
        }
        
        Optional<AppCartItem> cartItem = userCart.values().stream()
                .filter(item -> item.getId().equals(updateReqVO.getId()))
                .findFirst();
        
        if (cartItem.isPresent()) {
            if (updateReqVO.getCount() <= 0) {
                // 删除商品
                userCart.values().removeIf(item -> item.getId().equals(updateReqVO.getId()));
            } else {
                // 更新数量
                cartItem.get().setCount(updateReqVO.getCount());
                cartItem.get().setUpdateTime(new Date());
            }
            return success(true);
        }
        
        return success(false);
    }

    @PutMapping("/update-selected")
    @Operation(summary = "更新购物车商品选中状态")
    public CommonResult<Boolean> updateCartSelected(@Valid @RequestBody AppCartUpdateSelectedReqVO updateReqVO) {
        Long userId = getLoginUserId();
        
        Map<String, AppCartItem> userCart = USER_CART_MAP.get(userId);
        if (userCart == null) {
            return success(false);
        }
        
        for (Long id : updateReqVO.getIds()) {
            userCart.values().stream()
                    .filter(item -> item.getId().equals(id))
                    .findFirst()
                    .ifPresent(item -> {
                        item.setSelected(updateReqVO.getSelected());
                        item.setUpdateTime(new Date());
                    });
        }
        
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除购物车商品")
    @Parameter(name = "ids", description = "商品ID列表", required = true, example = "1,2,3")
    public CommonResult<Boolean> deleteCart(@RequestParam("ids") List<Long> ids) {
        Long userId = getLoginUserId();
        
        Map<String, AppCartItem> userCart = USER_CART_MAP.get(userId);
        if (userCart == null) {
            return success(false);
        }
        
        userCart.values().removeIf(item -> ids.contains(item.getId()));
        
        return success(true);
    }

    @GetMapping("/get-count")
    @Operation(summary = "获得购物车商品数量")
    public CommonResult<Integer> getCartCount() {
        Long userId = getLoginUserId();
        
        Map<String, AppCartItem> userCart = USER_CART_MAP.get(userId);
        if (userCart == null) {
            return success(0);
        }
        
        int totalCount = userCart.values().stream()
                .mapToInt(AppCartItem::getCount)
                .sum();
        
        return success(totalCount);
    }

    @GetMapping("/list")
    @Operation(summary = "获得购物车列表")
    public CommonResult<AppCartListRespVO> getCartList() {
        Long userId = getLoginUserId();
        
        Map<String, AppCartItem> userCart = USER_CART_MAP.get(userId);
        AppCartListRespVO respVO = new AppCartListRespVO();
        
        if (userCart == null || userCart.isEmpty()) {
            respVO.setValidList(Collections.emptyList());
            respVO.setInvalidList(Collections.emptyList());
            return success(respVO);
        }
        
        List<AppCartRespVO> validList = new ArrayList<>();
        List<AppCartRespVO> invalidList = new ArrayList<>();
        
        for (AppCartItem cartItem : userCart.values()) {
            AppCartRespVO cartVO = BeanUtils.toBean(cartItem, AppCartRespVO.class);
            
            // 检查商品是否仍然有效
            var dish = dishService.getDish(cartItem.getDishId());
            if (dish == null || dish.getStatus() != 1) {
                invalidList.add(cartVO);
                continue;
            }
            
            // 检查库存
            boolean available = dishInventoryService.checkStockAvailable(
                    cartItem.getMerchantId(), cartItem.getDishId(), null, 
                    cartItem.getExpectedDate(), cartItem.getTimeSlot(), cartItem.getCount());
            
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
        
        Map<String, AppCartItem> userCart = USER_CART_MAP.get(userId);
        if (userCart == null) {
            return success(null);
        }
        
        // 获取选中的商品
        List<AppCartItem> selectedItems = userCart.values().stream()
                .filter(item -> settlementReqVO.getCartIds().contains(item.getId()))
                .filter(AppCartItem::getSelected)
                .toList();
        
        if (selectedItems.isEmpty()) {
            return success(null);
        }
        
        AppCartSettlementRespVO respVO = new AppCartSettlementRespVO();
        
        // 按商家分组
        Map<Long, List<AppCartItem>> merchantGroups = selectedItems.stream()
                .collect(java.util.stream.Collectors.groupingBy(AppCartItem::getMerchantId));
        
        List<AppCartSettlementRespVO.MerchantGroup> merchantGroupList = new ArrayList<>();
        
        for (Map.Entry<Long, List<AppCartItem>> entry : merchantGroups.entrySet()) {
            Long merchantId = entry.getKey();
            List<AppCartItem> items = entry.getValue();
            
            AppCartSettlementRespVO.MerchantGroup group = new AppCartSettlementRespVO.MerchantGroup();
            group.setMerchantId(merchantId);
            
            // 获取商家信息
            var merchant = merchantService.getMerchant(merchantId);
            if (merchant != null) {
                group.setMerchantName(merchant.getName());
            }
            
            // 转换商品信息
            List<AppCartSettlementRespVO.CartItem> cartItems = items.stream()
                    .map(item -> {
                        AppCartSettlementRespVO.CartItem cartItem = new AppCartSettlementRespVO.CartItem();
                        cartItem.setId(item.getId());
                        cartItem.setDishId(item.getDishId());
                        cartItem.setDishName(item.getDishName());
                        cartItem.setCoverImage(item.getCoverImage());
                        cartItem.setPrice(item.getPrice());
                        cartItem.setCount(item.getCount());
                        cartItem.setSubtotal(item.getPrice() * item.getCount());
                        cartItem.setSpecType(item.getSpecType());
                        cartItem.setRemark(item.getRemark());
                        return cartItem;
                    })
                    .toList();
            
            group.setItems(cartItems);
            
            // 计算小计
            int subtotal = cartItems.stream()
                    .mapToInt(AppCartSettlementRespVO.CartItem::getSubtotal)
                    .sum();
            group.setSubtotal(subtotal);
            
            merchantGroupList.add(group);
        }
        
        respVO.setMerchantGroups(merchantGroupList);
        
        // 计算总计
        int totalPrice = merchantGroupList.stream()
                .mapToInt(AppCartSettlementRespVO.MerchantGroup::getSubtotal)
                .sum();
        
        respVO.setTotalPrice(totalPrice);
        respVO.setDiscountPrice(0);
        respVO.setDeliveryPrice(0);
        respVO.setPayPrice(totalPrice);
        
        return success(respVO);
    }

    @DeleteMapping("/clear")
    @Operation(summary = "清空购物车")
    public CommonResult<Boolean> clearCart() {
        Long userId = getLoginUserId();
        USER_CART_MAP.remove(userId);
        return success(true);
    }

    /**
     * 生成购物车键值
     */
    private String generateCartKey(Long merchantId, Long dishId, String specType, 
                                   Integer timeSlot, LocalDate expectedDate) {
        return String.format("%d_%d_%s_%d_%s", 
                merchantId, dishId, 
                specType != null ? specType : "default", 
                timeSlot, expectedDate.toString());
    }

    /**
     * 购物车商品内部类
     */
    public static class AppCartItem {
        private Long id;
        private Long userId;
        private Long merchantId;
        private Long dishId;
        private String dishName;
        private String coverImage;
        private Integer count;
        private Integer price;
        private String specType;
        private Integer timeSlot;
        private LocalDate expectedDate;
        private String remark;
        private Boolean selected;
        private Date createTime;
        private Date updateTime;

        // getters and setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public Long getMerchantId() { return merchantId; }
        public void setMerchantId(Long merchantId) { this.merchantId = merchantId; }
        public Long getDishId() { return dishId; }
        public void setDishId(Long dishId) { this.dishId = dishId; }
        public String getDishName() { return dishName; }
        public void setDishName(String dishName) { this.dishName = dishName; }
        public String getCoverImage() { return coverImage; }
        public void setCoverImage(String coverImage) { this.coverImage = coverImage; }
        public Integer getCount() { return count; }
        public void setCount(Integer count) { this.count = count; }
        public Integer getPrice() { return price; }
        public void setPrice(Integer price) { this.price = price; }
        public String getSpecType() { return specType; }
        public void setSpecType(String specType) { this.specType = specType; }
        public Integer getTimeSlot() { return timeSlot; }
        public void setTimeSlot(Integer timeSlot) { this.timeSlot = timeSlot; }
        public LocalDate getExpectedDate() { return expectedDate; }
        public void setExpectedDate(LocalDate expectedDate) { this.expectedDate = expectedDate; }
        public String getRemark() { return remark; }
        public void setRemark(String remark) { this.remark = remark; }
        public Boolean getSelected() { return selected; }
        public void setSelected(Boolean selected) { this.selected = selected; }
        public Date getCreateTime() { return createTime; }
        public void setCreateTime(Date createTime) { this.createTime = createTime; }
        public Date getUpdateTime() { return updateTime; }
        public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
    }

}