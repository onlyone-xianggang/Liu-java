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
    ErrorCode MERCHANT_NOT_OWNER = new ErrorCode(2_100_001_003, "您没有权限操作此店铺");

    // ========== 菜系模块 2-100-002-000 ==========
    ErrorCode CUISINE_CATEGORY_NOT_EXISTS = new ErrorCode(2_100_002_001, "菜系不存在");
    ErrorCode CUISINE_CATEGORY_NAME_DUPLICATE = new ErrorCode(2_100_002_002, "菜系名称已存在");

    // ========== 取餐点模块 2-100-003-000 ==========
    ErrorCode DELIVERY_POINT_NOT_EXISTS = new ErrorCode(2_100_003_001, "取餐点不存在");
    ErrorCode DELIVERY_POINT_NAME_DUPLICATE = new ErrorCode(2_100_003_002, "取餐点名称已存在");
    ErrorCode DELIVERY_POINT_REQUIRED = new ErrorCode(2_100_003_003, "请选择取餐点");
    ErrorCode DELIVERY_POINT_DISABLED = new ErrorCode(2_100_003_004, "取餐点已停用");
    ErrorCode DELIVERY_POINT_MERCHANT_MISMATCH = new ErrorCode(2_100_003_005, "取餐点不属于当前商家");
    ErrorCode DELIVERY_POINT_NOT_OPEN = new ErrorCode(2_100_003_006, "取餐点当前不在营业时段");
    ErrorCode DELIVERY_POINT_ADDRESS_REQUIRED = new ErrorCode(2_100_003_007, "详细地址不能为空");
    ErrorCode DELIVERY_POINT_IMAGE_REQUIRED = new ErrorCode(2_100_003_008, "交餐地址照片不能为空");

    // ========== 菜品模块 2-100-004-000 ==========
    ErrorCode DISH_NOT_EXISTS = new ErrorCode(2_100_004_001, "菜品不存在");
    ErrorCode DISH_NAME_DUPLICATE = new ErrorCode(2_100_004_002, "菜品名称已存在");
    ErrorCode DISH_BEVERAGE_DUPLICATE = new ErrorCode(2_100_004_009, "该饮品已存在");
    ErrorCode DISH_STATUS_INVALID = new ErrorCode(2_100_004_003, "菜品状态不正确");
    ErrorCode DISH_LUNCH_BOX_MISMATCH = new ErrorCode(2_100_004_004, "菜品不属于所选餐盒");
    ErrorCode LUNCH_BOX_NOT_EXISTS = new ErrorCode(2_100_004_005, "餐盒不存在");
    ErrorCode LUNCH_BOX_DISABLED = new ErrorCode(2_100_004_006, "餐盒已停用");
    ErrorCode LUNCH_BOX_HAS_DISHES = new ErrorCode(2_100_004_007, "餐盒下仍有菜品，无法删除");
    ErrorCode LUNCH_BOX_REQUIRED = new ErrorCode(2_100_004_008, "请先选择餐盒");

    // ========== 饮品分类模块 2-100-005-000 ==========
    ErrorCode BEVERAGE_CATEGORY_NOT_EXISTS = new ErrorCode(2_100_005_001, "饮品分类不存在");
    ErrorCode BEVERAGE_CATEGORY_NAME_DUPLICATE = new ErrorCode(2_100_005_002, "饮品分类名称已存在");

    // ========== 商家菜系关联模块 2-100-006-000 ==========
    ErrorCode MERCHANT_CUISINE_NOT_EXISTS = new ErrorCode(2_100_006_001, "商家菜系不存在");
    ErrorCode MERCHANT_CUISINE_DUPLICATE = new ErrorCode(2_100_006_002, "菜系ID已存在，请更换");
    ErrorCode MERCHANT_CUISINE_NAME_DUPLICATE = new ErrorCode(2_100_006_003, "菜系名称已存在，请更换");

    // ========== 订单模块 2-100-007-000 ==========
    ErrorCode ORDER_NOT_EXISTS = new ErrorCode(2_100_007_001, "订单不存在");
    ErrorCode ORDER_STATUS_INVALID = new ErrorCode(2_100_007_002, "订单状态不正确");
    ErrorCode ORDER_CANCEL_FAIL = new ErrorCode(2_100_007_003, "订单取消失败");
    ErrorCode ORDER_UPDATE_PAID_FAIL = new ErrorCode(2_100_007_004, "订单支付状态更新失败");
    ErrorCode ORDER_MEAL_TIME_NOT_ALLOWED = new ErrorCode(2_100_007_005, "不在可下单时段，请调整餐段或取餐日期");
    ErrorCode ORDER_MEAL_QUOTA_EXCEEDED = new ErrorCode(2_100_007_006, "该餐段接单已满，请选择其他日期或餐段");
    ErrorCode ORDER_PICKUP_CODE_INVALID = new ErrorCode(2_100_007_007, "取餐码无效");
    ErrorCode ORDER_PICKUP_FAIL_STATUS = new ErrorCode(2_100_007_008, "订单不是待取餐状态，无法核销");
    ErrorCode ORDER_NOT_BELONG_MERCHANT = new ErrorCode(2_100_007_009, "订单不属于当前商家");
    ErrorCode STAFF_PERMISSION_DENIED = new ErrorCode(2_100_007_010, "无操作权限");
    ErrorCode ORDER_DELIVER_FAIL_STATUS = new ErrorCode(2_100_007_011, "订单不是配送中状态，无法确认送达");
    ErrorCode ORDER_CONFIRM_PICKUP_FAIL_STATUS = new ErrorCode(2_100_007_012, "订单不是已送达状态，无法确认取餐");
    ErrorCode DELIVERY_LOCATION_APPLY_NOT_EXISTS = new ErrorCode(2_100_007_013, "配餐地点申请不存在");
    ErrorCode ORDER_DAMAGE_CLAIM_NOT_EXISTS = new ErrorCode(2_100_007_014, "餐损申请不存在");
    ErrorCode ORDER_CLOSED_HOLIDAY = new ErrorCode(2_100_007_015, "周日及法定节假日不可点餐");
    ErrorCode ORDER_MEAL_SLOT_INVALID = new ErrorCode(2_100_007_016, "当前不可选择该送餐时段，请刷新后重选");

    // ========== 库存模块 2-100-008-000 ==========
    ErrorCode INVENTORY_NOT_EXISTS = new ErrorCode(2_100_008_001, "库存不存在");
    ErrorCode INVENTORY_NOT_ENOUGH = new ErrorCode(2_100_008_002, "库存不足");

    // ========== 优惠券模块 2-100-009-000 ==========
    ErrorCode COUPON_TEMPLATE_NOT_EXISTS = new ErrorCode(2_100_009_001, "优惠券模板不存在");
    ErrorCode USER_COUPON_NOT_EXISTS = new ErrorCode(2_100_009_002, "用户优惠券不存在");
    ErrorCode COUPON_EXPIRED = new ErrorCode(2_100_009_003, "优惠券已过期");
    ErrorCode COUPON_USED = new ErrorCode(2_100_009_004, "优惠券已使用");
    ErrorCode COUPON_RECEIVE_LIMIT = new ErrorCode(2_100_009_005, "已达优惠券领取上限");
    ErrorCode COUPON_TEMPLATE_SOLD_OUT = new ErrorCode(2_100_009_006, "优惠券已领完");
    ErrorCode COUPON_NOT_USABLE = new ErrorCode(2_100_009_007, "优惠券不可用");
    ErrorCode COUPON_RECEIVE_ONLY_LOTTERY = new ErrorCode(2_100_009_008, "优惠券仅可通过抽奖获得");

    // ========== 抽奖活动模块 2-100-010-000 ==========
    ErrorCode LOTTERY_ACTIVITY_NOT_EXISTS = new ErrorCode(2_100_010_001, "抽奖活动不存在");
    ErrorCode LOTTERY_RECORD_NOT_EXISTS = new ErrorCode(2_100_010_002, "抽奖记录不存在");
    ErrorCode LOTTERY_COUNT_LIMIT = new ErrorCode(2_100_010_003, "抽奖次数已用完");
    ErrorCode LOTTERY_ACTIVITY_TIME_INVALID = new ErrorCode(2_100_010_004, "活动时间范围不正确");
    ErrorCode LOTTERY_ACTIVITY_NOT_ACTIVE = new ErrorCode(2_100_010_005, "抽奖活动未生效或已过期");
    ErrorCode LOTTERY_PRIZE_NOT_ENOUGH = new ErrorCode(2_100_010_006, "奖品库存不足");
    ErrorCode LOTTERY_PAID_NOT_ENABLED = new ErrorCode(2_100_010_007, "活动未开启付费抽奖");
    ErrorCode LOTTERY_PAID_ORDER_INVALID = new ErrorCode(2_100_010_008, "付费抽奖支付单无效或未支付");
    ErrorCode LOTTERY_PAID_ORDER_USED = new ErrorCode(2_100_010_009, "该支付单已用于抽奖");
    ErrorCode LOTTERY_PAID_DISABLED = new ErrorCode(2_100_010_010, "不支持付费抽奖");
    ErrorCode LOTTERY_AD_CHANCE_LIMIT = new ErrorCode(2_100_010_011, "今日广告抽奖次数已达上限");

    // ========== 营业时间规则模块 2-100-011-000 ==========
    ErrorCode MERCHANT_SCHEDULE_NOT_EXISTS = new ErrorCode(2_100_011_001, "商家营业时间规则不存在");
    ErrorCode MERCHANT_SCHEDULE_MEAL_TYPE_DUPLICATE = new ErrorCode(2_100_011_002, "该商家的餐段类型已存在");
    ErrorCode MERCHANT_SCHEDULE_OVERRIDE_NOT_EXISTS = new ErrorCode(2_100_011_003, "商家特殊日期规则不存在");
    ErrorCode MERCHANT_SCHEDULE_OVERRIDE_DUPLICATE = new ErrorCode(2_100_011_004, "该商家的特殊日期和餐段组合已存在");

    // ========== 商家公告模块 2-100-012-000 ==========
    ErrorCode MERCHANT_ANNOUNCEMENT_NOT_EXISTS = new ErrorCode(2_100_012_001, "商家公告不存在");

    // ========== 首页配置模块 2-100-013-000 ==========
    ErrorCode HOMEPAGE_CONFIG_NOT_EXISTS = new ErrorCode(2_100_013_001, "首页配置不存在");
    ErrorCode CONFIG_NOT_EXISTS = new ErrorCode(2_100_013_002, "店铺配置不存在");

    // ========== 购物车模块 2-100-014-000 ==========
    ErrorCode CART_NOT_EXISTS = new ErrorCode(2_100_014_001, "购物车商品不存在");

    // ========== 评价模块 2-100-015-000 ==========
    ErrorCode COMMENT_EXISTS = new ErrorCode(2_100_015_001, "该订单明细已评价");

    // ========== 食材/周菜谱 2-100-016-000 ==========
    ErrorCode INGREDIENT_NOT_EXISTS = new ErrorCode(2_100_016_001, "食材展示不存在");
    ErrorCode WEEK_MENU_NOT_EXISTS = new ErrorCode(2_100_016_002, "周菜谱不存在");
    ErrorCode WEEK_MENU_DAY_EXISTS = new ErrorCode(2_100_016_003, "该商家当日周菜谱已存在");
    ErrorCode ALBUM_TITLE_IMG_INVALID = new ErrorCode(2_100_016_004, "标题与图片数量须一致且不能为空");

    // ========== 积分模块 2-100-017-000 ==========
    ErrorCode POINTS_NOT_ENOUGH = new ErrorCode(2_100_017_001, "积分不足");

}