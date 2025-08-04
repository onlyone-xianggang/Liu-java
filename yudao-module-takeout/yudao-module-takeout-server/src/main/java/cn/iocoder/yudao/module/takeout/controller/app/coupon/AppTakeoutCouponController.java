package cn.iocoder.yudao.module.takeout.controller.app.coupon;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.app.coupon.vo.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 外卖优惠券")
@RestController
@RequestMapping("/takeout/coupon")
@Validated
@Slf4j
public class AppTakeoutCouponController {

    // 模拟优惠券模板存储
    private static final Map<Long, AppCouponTemplate> COUPON_TEMPLATE_MAP = new ConcurrentHashMap<>();
    // 模拟用户优惠券存储
    private static final Map<Long, List<AppUserCoupon>> USER_COUPON_MAP = new ConcurrentHashMap<>();

    static {
        // 初始化一些示例优惠券模板
        initSampleCouponTemplates();
    }

    @GetMapping("/template/page")
    @Operation(summary = "获得优惠券模板分页")
    public CommonResult<PageResult<AppCouponTemplateRespVO>> getCouponTemplatePage(@Valid AppCouponTemplatePageReqVO pageReqVO) {
        // 过滤可用的优惠券模板
        List<AppCouponTemplateRespVO> list = COUPON_TEMPLATE_MAP.values().stream()
                .filter(template -> template.getStatus() == 1) // 只显示启用的
                .filter(template -> template.getStartTime().isBefore(LocalDateTime.now()))
                .filter(template -> template.getEndTime().isAfter(LocalDateTime.now()))
                .filter(template -> template.getTotalCount() > template.getReceivedCount())
                .map(template -> BeanUtils.toBean(template, AppCouponTemplateRespVO.class))
                .sorted(Comparator.comparing(AppCouponTemplateRespVO::getCreateTime).reversed())
                .toList();
        
        // 模拟分页
        int pageSize = pageReqVO.getPageSize();
        int pageNo = pageReqVO.getPageNo();
        int fromIndex = (pageNo - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, list.size());
        
        List<AppCouponTemplateRespVO> pageList = fromIndex < list.size() ? 
                list.subList(fromIndex, toIndex) : Collections.emptyList();
        
        return success(new PageResult<>(pageList, (long) list.size()));
    }

    @PostMapping("/template/receive")
    @Operation(summary = "领取优惠券")
    @Parameter(name = "templateId", description = "优惠券模板ID", required = true, example = "1024")
    public CommonResult<Boolean> receiveCoupon(@RequestParam("templateId") Long templateId) {
        Long userId = getLoginUserId();
        
        AppCouponTemplate template = COUPON_TEMPLATE_MAP.get(templateId);
        if (template == null || template.getStatus() != 1) {
            return success(false);
        }
        
        // 检查是否可以领取
        if (template.getReceivedCount() >= template.getTotalCount()) {
            return success(false); // 已抢完
        }
        
        // 检查用户是否已领取过
        List<AppUserCoupon> userCoupons = USER_COUPON_MAP.computeIfAbsent(userId, k -> new ArrayList<>());
        boolean alreadyReceived = userCoupons.stream()
                .anyMatch(coupon -> coupon.getTemplateId().equals(templateId));
        
        if (alreadyReceived) {
            return success(false); // 已领取过
        }
        
        // 创建用户优惠券
        AppUserCoupon userCoupon = new AppUserCoupon();
        userCoupon.setId(System.currentTimeMillis());
        userCoupon.setUserId(userId);
        userCoupon.setTemplateId(templateId);
        userCoupon.setMerchantId(template.getMerchantId());
        userCoupon.setName(template.getName());
        userCoupon.setDescription(template.getDescription());
        userCoupon.setType(template.getType());
        userCoupon.setValue(template.getValue());
        userCoupon.setMinAmount(template.getMinAmount());
        userCoupon.setMaxAmount(template.getMaxAmount());
        userCoupon.setStatus(1); // 未使用
        userCoupon.setStartDate(LocalDate.now());
        userCoupon.setExpireDate(LocalDate.now().plusDays(template.getValidDays()));
        userCoupon.setCreateTime(LocalDateTime.now());
        
        userCoupons.add(userCoupon);
        
        // 更新模板领取数量
        template.setReceivedCount(template.getReceivedCount() + 1);
        
        return success(true);
    }

    @GetMapping("/my/page")
    @Operation(summary = "获得我的优惠券分页")
    public CommonResult<PageResult<AppUserCouponRespVO>> getMyCouponPage(@Valid AppUserCouponPageReqVO pageReqVO) {
        Long userId = getLoginUserId();
        
        List<AppUserCoupon> userCoupons = USER_COUPON_MAP.getOrDefault(userId, Collections.emptyList());
        
        // 过滤条件
        List<AppUserCouponRespVO> list = userCoupons.stream()
                .filter(coupon -> pageReqVO.getStatus() == null || coupon.getStatus().equals(pageReqVO.getStatus()))
                .filter(coupon -> pageReqVO.getMerchantId() == null || Objects.equals(coupon.getMerchantId(), pageReqVO.getMerchantId()))
                .map(this::buildUserCouponRespVO)
                .sorted(Comparator.comparing(AppUserCouponRespVO::getCreateTime).reversed())
                .toList();
        
        // 模拟分页
        int pageSize = pageReqVO.getPageSize();
        int pageNo = pageReqVO.getPageNo();
        int fromIndex = (pageNo - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, list.size());
        
        List<AppUserCouponRespVO> pageList = fromIndex < list.size() ? 
                list.subList(fromIndex, toIndex) : Collections.emptyList();
        
        return success(new PageResult<>(pageList, (long) list.size()));
    }

    @GetMapping("/my/available")
    @Operation(summary = "获得可用优惠券列表")
    @Parameter(name = "merchantId", description = "商家ID", example = "1024")
    @Parameter(name = "amount", description = "订单金额（分）", example = "5000")
    public CommonResult<List<AppUserCouponRespVO>> getAvailableCoupons(
            @RequestParam(value = "merchantId", required = false) Long merchantId,
            @RequestParam(value = "amount", required = false) Integer amount) {
        
        Long userId = getLoginUserId();
        
        List<AppUserCoupon> userCoupons = USER_COUPON_MAP.getOrDefault(userId, Collections.emptyList());
        
        LocalDate today = LocalDate.now();
        
        List<AppUserCouponRespVO> availableList = userCoupons.stream()
                .filter(coupon -> coupon.getStatus() == 1) // 未使用
                .filter(coupon -> !coupon.getExpireDate().isBefore(today)) // 未过期
                .filter(coupon -> merchantId == null || coupon.getMerchantId() == null || 
                               Objects.equals(coupon.getMerchantId(), merchantId)) // 商家匹配
                .filter(coupon -> amount == null || coupon.getMinAmount() == null || 
                               amount >= coupon.getMinAmount()) // 满足使用条件
                .map(this::buildUserCouponRespVO)
                .sorted((c1, c2) -> Integer.compare(c2.getValue(), c1.getValue())) // 按优惠力度排序
                .toList();
        
        return success(availableList);
    }

    @GetMapping("/my/count")
    @Operation(summary = "获得我的优惠券数量统计")
    public CommonResult<Map<String, Long>> getMyCouponCount() {
        Long userId = getLoginUserId();
        
        List<AppUserCoupon> userCoupons = USER_COUPON_MAP.getOrDefault(userId, Collections.emptyList());
        LocalDate today = LocalDate.now();
        
        long totalCount = userCoupons.size();
        long unusedCount = userCoupons.stream()
                .filter(coupon -> coupon.getStatus() == 1)
                .filter(coupon -> !coupon.getExpireDate().isBefore(today))
                .count();
        long usedCount = userCoupons.stream()
                .filter(coupon -> coupon.getStatus() == 2)
                .count();
        long expiredCount = userCoupons.stream()
                .filter(coupon -> coupon.getStatus() == 1 && coupon.getExpireDate().isBefore(today))
                .count();
        
        Map<String, Long> countMap = Map.of(
            "total", totalCount,
            "unused", unusedCount,
            "used", usedCount,
            "expired", expiredCount
        );
        
        return success(countMap);
    }

    @GetMapping("/check-usable")
    @Operation(summary = "检查优惠券是否可用")
    @Parameter(name = "couponId", description = "用户优惠券ID", required = true, example = "1024")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1")
    @Parameter(name = "amount", description = "订单金额（分）", required = true, example = "5000")
    public CommonResult<AppCouponCheckRespVO> checkCouponUsable(
            @RequestParam("couponId") Long couponId,
            @RequestParam("merchantId") Long merchantId,
            @RequestParam("amount") Integer amount) {
        
        Long userId = getLoginUserId();
        
        List<AppUserCoupon> userCoupons = USER_COUPON_MAP.getOrDefault(userId, Collections.emptyList());
        Optional<AppUserCoupon> couponOpt = userCoupons.stream()
                .filter(coupon -> coupon.getId().equals(couponId))
                .findFirst();
        
        AppCouponCheckRespVO checkResult = new AppCouponCheckRespVO();
        checkResult.setCouponId(couponId);
        
        if (couponOpt.isEmpty()) {
            checkResult.setUsable(false);
            checkResult.setMessage("优惠券不存在");
            return success(checkResult);
        }
        
        AppUserCoupon coupon = couponOpt.get();
        
        // 检查各种条件
        if (coupon.getStatus() != 1) {
            checkResult.setUsable(false);
            checkResult.setMessage("优惠券已使用或已过期");
            return success(checkResult);
        }
        
        if (coupon.getExpireDate().isBefore(LocalDate.now())) {
            checkResult.setUsable(false);
            checkResult.setMessage("优惠券已过期");
            return success(checkResult);
        }
        
        if (coupon.getMerchantId() != null && !coupon.getMerchantId().equals(merchantId)) {
            checkResult.setUsable(false);
            checkResult.setMessage("优惠券不适用于该商家");
            return success(checkResult);
        }
        
        if (coupon.getMinAmount() != null && amount < coupon.getMinAmount()) {
            checkResult.setUsable(false);
            checkResult.setMessage(String.format("订单金额需满%d分才可使用", coupon.getMinAmount()));
            return success(checkResult);
        }
        
        // 计算优惠金额
        int discountAmount = calculateDiscountAmount(coupon, amount);
        
        checkResult.setUsable(true);
        checkResult.setMessage("可以使用");
        checkResult.setDiscountAmount(discountAmount);
        
        return success(checkResult);
    }

    /**
     * 构建用户优惠券响应 VO
     */
    private AppUserCouponRespVO buildUserCouponRespVO(AppUserCoupon userCoupon) {
        AppUserCouponRespVO respVO = BeanUtils.toBean(userCoupon, AppUserCouponRespVO.class);
        
        LocalDate today = LocalDate.now();
        
        // 设置状态描述
        if (userCoupon.getStatus() == 2) {
            respVO.setStatusName("已使用");
        } else if (userCoupon.getExpireDate().isBefore(today)) {
            respVO.setStatusName("已过期");
            respVO.setStatus(3); // 标记为已过期
        } else {
            respVO.setStatusName("未使用");
        }
        
        // 设置类型描述
        if (userCoupon.getType() != null) {
            respVO.setTypeName(switch (userCoupon.getType()) {
                case 1 -> "折扣券";
                case 2 -> "现金券";
                case 3 -> "礼品券";
                default -> "未知";
            });
        }
        
        // 计算剩余天数
        if (userCoupon.getExpireDate().isAfter(today)) {
            long daysLeft = today.until(userCoupon.getExpireDate()).getDays();
            respVO.setDaysLeft((int) daysLeft);
        } else {
            respVO.setDaysLeft(0);
        }
        
        return respVO;
    }

    /**
     * 计算优惠金额
     */
    private int calculateDiscountAmount(AppUserCoupon coupon, int orderAmount) {
        if (coupon.getType() == 1) {
            // 折扣券：coupon.getValue() 是折扣率*100，例如85表示8.5折
            int discountAmount = orderAmount - (orderAmount * coupon.getValue() / 100);
            if (coupon.getMaxAmount() != null && discountAmount > coupon.getMaxAmount()) {
                discountAmount = coupon.getMaxAmount();
            }
            return discountAmount;
        } else if (coupon.getType() == 2) {
            // 现金券：coupon.getValue() 直接是减免金额
            return Math.min(coupon.getValue(), orderAmount);
        }
        return 0;
    }

    /**
     * 初始化示例优惠券模板
     */
    private static void initSampleCouponTemplates() {
        // 新用户优惠券
        AppCouponTemplate template1 = new AppCouponTemplate();
        template1.setId(1L);
        template1.setName("新用户立减5元");
        template1.setDescription("新用户专享，满30元可用");
        template1.setType(2);
        template1.setValue(500);
        template1.setMinAmount(3000);
        template1.setValidDays(30);
        template1.setTotalCount(1000);
        template1.setReceivedCount(156);
        template1.setStartTime(LocalDateTime.now().minusDays(1));
        template1.setEndTime(LocalDateTime.now().plusDays(30));
        template1.setStatus(1);
        template1.setCreateTime(LocalDateTime.now().minusDays(5));
        
        // 满减优惠券
        AppCouponTemplate template2 = new AppCouponTemplate();
        template2.setId(2L);
        template2.setName("满50减10");
        template2.setDescription("全场通用，满50元减10元");
        template2.setType(2);
        template2.setValue(1000);
        template2.setMinAmount(5000);
        template2.setValidDays(15);
        template2.setTotalCount(500);
        template2.setReceivedCount(89);
        template2.setStartTime(LocalDateTime.now().minusDays(2));
        template2.setEndTime(LocalDateTime.now().plusDays(15));
        template2.setStatus(1);
        template2.setCreateTime(LocalDateTime.now().minusDays(3));
        
        COUPON_TEMPLATE_MAP.put(1L, template1);
        COUPON_TEMPLATE_MAP.put(2L, template2);
    }

    // 内部类
    public static class AppCouponTemplate {
        private Long id;
        private Long merchantId;
        private String name;
        private String description;
        private Integer type;
        private Integer value;
        private Integer minAmount;
        private Integer maxAmount;
        private Integer validDays;
        private Integer totalCount;
        private Integer receivedCount;
        private Integer usedCount;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private Integer status;
        private LocalDateTime createTime;

        // getters and setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getMerchantId() { return merchantId; }
        public void setMerchantId(Long merchantId) { this.merchantId = merchantId; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Integer getType() { return type; }
        public void setType(Integer type) { this.type = type; }
        public Integer getValue() { return value; }
        public void setValue(Integer value) { this.value = value; }
        public Integer getMinAmount() { return minAmount; }
        public void setMinAmount(Integer minAmount) { this.minAmount = minAmount; }
        public Integer getMaxAmount() { return maxAmount; }
        public void setMaxAmount(Integer maxAmount) { this.maxAmount = maxAmount; }
        public Integer getValidDays() { return validDays; }
        public void setValidDays(Integer validDays) { this.validDays = validDays; }
        public Integer getTotalCount() { return totalCount; }
        public void setTotalCount(Integer totalCount) { this.totalCount = totalCount; }
        public Integer getReceivedCount() { return receivedCount; }
        public void setReceivedCount(Integer receivedCount) { this.receivedCount = receivedCount; }
        public Integer getUsedCount() { return usedCount; }
        public void setUsedCount(Integer usedCount) { this.usedCount = usedCount; }
        public LocalDateTime getStartTime() { return startTime; }
        public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
        public LocalDateTime getEndTime() { return endTime; }
        public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
        public Integer getStatus() { return status; }
        public void setStatus(Integer status) { this.status = status; }
        public LocalDateTime getCreateTime() { return createTime; }
        public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    }

    public static class AppUserCoupon {
        private Long id;
        private Long userId;
        private Long templateId;
        private Long merchantId;
        private String name;
        private String description;
        private Integer type;
        private Integer value;
        private Integer minAmount;
        private Integer maxAmount;
        private Integer status;
        private LocalDate startDate;
        private LocalDate expireDate;
        private LocalDateTime usedTime;
        private Long usedOrderId;
        private LocalDateTime createTime;

        // getters and setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public Long getTemplateId() { return templateId; }
        public void setTemplateId(Long templateId) { this.templateId = templateId; }
        public Long getMerchantId() { return merchantId; }
        public void setMerchantId(Long merchantId) { this.merchantId = merchantId; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Integer getType() { return type; }
        public void setType(Integer type) { this.type = type; }
        public Integer getValue() { return value; }
        public void setValue(Integer value) { this.value = value; }
        public Integer getMinAmount() { return minAmount; }
        public void setMinAmount(Integer minAmount) { this.minAmount = minAmount; }
        public Integer getMaxAmount() { return maxAmount; }
        public void setMaxAmount(Integer maxAmount) { this.maxAmount = maxAmount; }
        public Integer getStatus() { return status; }
        public void setStatus(Integer status) { this.status = status; }
        public LocalDate getStartDate() { return startDate; }
        public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
        public LocalDate getExpireDate() { return expireDate; }
        public void setExpireDate(LocalDate expireDate) { this.expireDate = expireDate; }
        public LocalDateTime getUsedTime() { return usedTime; }
        public void setUsedTime(LocalDateTime usedTime) { this.usedTime = usedTime; }
        public Long getUsedOrderId() { return usedOrderId; }
        public void setUsedOrderId(Long usedOrderId) { this.usedOrderId = usedOrderId; }
        public LocalDateTime getCreateTime() { return createTime; }
        public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    }

}