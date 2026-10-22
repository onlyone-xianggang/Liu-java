package cn.iocoder.yudao.module.takeout.dal.dataobject.deliverypoint;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 外卖取餐点 DO
 *
 * @author 芋道源码
 */
@TableName(value = "takeout_delivery_point", autoResultMap = true)
@KeySequence("takeout_delivery_point_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryPointDO extends BaseDO {

    /**
     * 取餐点ID
     */
    @TableId
    private Long id;

    /**
     * 关联商家ID
     */
    private Long merchantId;

    /**
     * 取餐点名称
     */
    private String pointName;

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
     * 场景图片URL数组（JSON格式）
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> sceneImages;

    /**
     * 纬度
     */
    private BigDecimal latitude;

    /**
     * 经度
     */
    private BigDecimal longitude;

    /**
     * 营业时间段，例如11:40~12:30,17:50~18:20
     */
    private String openHours;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 状态（0禁用/1启用）
     */
    private Integer status;

    /**
     * 排序序号
     */
    private Integer sortOrder;

}