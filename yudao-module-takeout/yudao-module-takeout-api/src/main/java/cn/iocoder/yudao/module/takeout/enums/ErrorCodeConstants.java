package cn.iocoder.yudao.module.takeout.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * takeout 错误码枚举类
 *
 * takeout 系统，使用 2-100-000-000 段
 */
public interface ErrorCodeConstants {

    // ========== 商家模块 2-100-001-000 ==========
    ErrorCode MERCHANT_NOT_EXISTS = new ErrorCode(2_100_001_001, "商家不存在");
    ErrorCode MERCHANT_NAME_DUPLICATE = new ErrorCode(2_100_001_002, "商家名称已存在");

    // ========== 菜系模块 2-100-002-000 ==========
    ErrorCode CUISINE_CATEGORY_NOT_EXISTS = new ErrorCode(2_100_002_001, "菜系不存在");
    ErrorCode CUISINE_CATEGORY_NAME_DUPLICATE = new ErrorCode(2_100_002_002, "菜系名称已存在");

    // ========== 取餐点模块 2-100-003-000 ==========
    ErrorCode DELIVERY_POINT_NOT_EXISTS = new ErrorCode(2_100_003_001, "取餐点不存在");
    ErrorCode DELIVERY_POINT_NAME_DUPLICATE = new ErrorCode(2_100_003_002, "取餐点名称已存在");

    // ========== 菜品模块 2-100-004-000 ==========
    ErrorCode DISH_NOT_EXISTS = new ErrorCode(2_100_004_001, "菜品不存在");
    ErrorCode DISH_NAME_DUPLICATE = new ErrorCode(2_100_004_002, "菜品名称已存在");
    ErrorCode DISH_STATUS_INVALID = new ErrorCode(2_100_004_003, "菜品状态不正确");

    // ========== 饮品分类模块 2-100-005-000 ==========
    ErrorCode BEVERAGE_CATEGORY_NOT_EXISTS = new ErrorCode(2_100_005_001, "饮品分类不存在");
    ErrorCode BEVERAGE_CATEGORY_NAME_DUPLICATE = new ErrorCode(2_100_005_002, "饮品分类名称已存在");

    // ========== 商家菜系关联模块 2-100-006-000 ==========
    ErrorCode MERCHANT_CUISINE_NOT_EXISTS = new ErrorCode(2_100_006_001, "商家菜系关联不存在");
    ErrorCode MERCHANT_CUISINE_DUPLICATE = new ErrorCode(2_100_006_002, "商家菜系关联已存在");

    // ========== 订单模块 2-100-007-000 ==========
    ErrorCode ORDER_NOT_EXISTS = new ErrorCode(2_100_007_001, "订单不存在");
    ErrorCode ORDER_STATUS_INVALID = new ErrorCode(2_100_007_002, "订单状态不正确");
    ErrorCode ORDER_CANCEL_FAIL = new ErrorCode(2_100_007_003, "订单取消失败");

    // ========== 库存模块 2-100-008-000 ==========
    ErrorCode INVENTORY_NOT_EXISTS = new ErrorCode(2_100_008_001, "库存不存在");
    ErrorCode INVENTORY_NOT_ENOUGH = new ErrorCode(2_100_008_002, "库存不足");

    // ========== 优惠券模块 2-100-009-000 ==========
    ErrorCode COUPON_TEMPLATE_NOT_EXISTS = new ErrorCode(2_100_009_001, "优惠券模板不存在");
    ErrorCode USER_COUPON_NOT_EXISTS = new ErrorCode(2_100_009_002, "用户优惠券不存在");
    ErrorCode COUPON_EXPIRED = new ErrorCode(2_100_009_003, "优惠券已过期");
    ErrorCode COUPON_USED = new ErrorCode(2_100_009_004, "优惠券已使用");

    // ========== 抽奖活动模块 2-100-010-000 ==========
    ErrorCode LOTTERY_ACTIVITY_NOT_EXISTS = new ErrorCode(2_100_010_001, "抽奖活动不存在");
    ErrorCode LOTTERY_RECORD_NOT_EXISTS = new ErrorCode(2_100_010_002, "抽奖记录不存在");
    ErrorCode LOTTERY_COUNT_LIMIT = new ErrorCode(2_100_010_003, "抽奖次数已用完");
    ErrorCode LOTTERY_ACTIVITY_TIME_INVALID = new ErrorCode(2_100_010_004, "活动时间范围不正确");
    ErrorCode LOTTERY_ACTIVITY_NOT_ACTIVE = new ErrorCode(2_100_010_005, "抽奖活动未生效或已过期");
    ErrorCode LOTTERY_PRIZE_NOT_ENOUGH = new ErrorCode(2_100_010_006, "奖品库存不足");

    // ========== 营业时间规则模块 2-100-011-000 ==========
    ErrorCode MERCHANT_SCHEDULE_NOT_EXISTS = new ErrorCode(2_100_011_001, "商家营业时间规则不存在");
    ErrorCode MERCHANT_SCHEDULE_MEAL_TYPE_DUPLICATE = new ErrorCode(2_100_011_002, "该商家的餐段类型已存在");
    ErrorCode MERCHANT_SCHEDULE_OVERRIDE_NOT_EXISTS = new ErrorCode(2_100_011_003, "商家特殊日期规则不存在");
    ErrorCode MERCHANT_SCHEDULE_OVERRIDE_DUPLICATE = new ErrorCode(2_100_011_004, "该商家的特殊日期和餐段组合已存在");

    // ========== 商家公告模块 2-100-012-000 ==========
    ErrorCode MERCHANT_ANNOUNCEMENT_NOT_EXISTS = new ErrorCode(2_100_012_001, "商家公告不存在");

    // ========== 首页配置模块 2-100-013-000 ==========
    ErrorCode HOMEPAGE_CONFIG_NOT_EXISTS = new ErrorCode(2_100_013_001, "首页配置不存在");

}