package cn.iocoder.yudao.module.takeout.dal.dataobject.order;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 外卖订单 DO
 *
 * @author 芋道源码
 */
@TableName("takeout_order")
@KeySequence("takeout_order_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDO extends BaseDO {

    /**
     * 订单ID
     */
    @TableId
    private Long id;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 商家ID
     */
    private Long merchantId;

    /**
     * 下单餐盒ID
     */
    private Long lunchBoxId;

    /**
     * 餐盒费快照（分）
     */
    private Integer lunchBoxPrice;

    /**
     * 餐盒容量快照（克）
     */
    private Integer lunchBoxCapacity;

    /**
     * 餐盒名称快照
     */
    private String lunchBoxName;

    /**
     * 用户ID（关联system_users表）
     */
    private Long userId;

    /**
     * 取餐点ID
     */
    private Long deliveryPointId;

    /**
     * 取餐地址文本快照
     */
    private String pickupAddress;

    /**
     * 取餐码（支付成功后生成，供取餐核销）
     */
    private String pickupCode;

    /**
     * 餐段类型（1午餐/2晚餐）
     */
    private Integer mealType;

    /**
     * 期望取餐日期
     */
    private LocalDate expectedDate;

    /**
     * 商品清单（JSON格式）
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<OrderItemDTO> items;

    /**
     * 原始金额（分）
     */
    private Integer originalAmount;

    /**
     * 优惠金额（分）
     */
    private Integer discountAmount;

    /**
     * 实付金额（分）
     */
    private Integer totalAmount;

    /**
     * 使用的优惠券ID
     */
    private Long couponId;

    /**
     * 使用的积分数
     */
    private Integer usedPoints;

    /**
     * 优惠券名称
     */
    private String couponName;

    /**
     * 订单备注
     */
    private String notes;

    /**
     * 订单状态（0待支付/1待出餐/2配送中/3已送达/4已完成/5已取消）
     */
    private Integer status;

    /**
     * 支付订单编号（关联pay_order表）
     */
    private Long payOrderId;

    /**
     * 支付时间
     */
    private LocalDateTime paymentTime;

    /**
     * 商家接单时间
     */
    private LocalDateTime acceptedTime;

    /**
     * 开始制作时间
     */
    private LocalDateTime preparingTime;

    /**
     * 制作完成时间
     */
    private LocalDateTime readyTime;

    /**
     * 送达时间
     */
    private LocalDateTime deliveredTime;

    /**
     * 订单完成时间
     */
    private LocalDateTime completedTime;

    /**
     * 取消时间
     */
    private LocalDateTime canceledTime;

    /**
     * 取消原因
     */
    private String cancelReason;

    /**
     * 自动取消时间
     */
    private LocalDateTime autoCancelTime;

    /**
     * 点赞状态（0未操作/1点赞/2踩）
     */
    private Integer likeStatus;

    /**
     * 用户评分（1.0-5.0分）
     */
    private BigDecimal userRating;

    // ========== 外卖打印平台预留（对接由外部完成） ==========

    /**
     * 打印状态（0未推送/1已推送/2成功/3失败）
     */
    private Integer printStatus;

    /**
     * 打印平台标识
     */
    private String printPlatform;

    /**
     * 外部打印单据号
     */
    private String printTicketNo;

    /**
     * 出单内容快照/扩展（JSON 文本，对接方写入）
     */
    private String printContent;

    /**
     * 打印时间
     */
    private LocalDateTime printTime;

    /**
     * 打印失败原因
     */
    private String printErrorMsg;

}