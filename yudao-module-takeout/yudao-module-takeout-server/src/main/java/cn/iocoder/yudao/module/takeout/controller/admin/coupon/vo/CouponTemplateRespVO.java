package cn.iocoder.yudao.module.takeout.controller.admin.coupon.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 优惠券模板 Response VO")
@Data
public class CouponTemplateRespVO {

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
    private Integer maxReceiveCount;
    private Integer applicableScope;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
    private LocalDateTime createTime;

}
