package cn.iocoder.yudao.module.takeout.api.merchant.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 外卖商家 Response DTO
 *
 * @author 芋道源码
 */
@Data
public class MerchantRespDTO {

    /**
     * 商家ID
     */
    private Long id;

    /**
     * 商家名称
     */
    private String name;

    /**
     * 营业执照URL
     */
    private String licenseUrl;

    /**
     * 省份
     */
    private String province;

    /**
     * 城市
     */
    private String city;

    /**
     * 区县
     */
    private String district;

    /**
     * 详细地址
     */
    private String addressDetail;

    /**
     * 纬度
     */
    private BigDecimal latitude;

    /**
     * 经度
     */
    private BigDecimal longitude;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 营业状态（1营业/0歇业）
     */
    private Integer businessStatus;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

}