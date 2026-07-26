package cn.iocoder.yudao.module.takeout.dal.dataobject.merchant;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * 外卖商家 DO
 *
 * @author 芋道源码
 */
@TableName("takeout_merchant")
@KeySequence("takeout_merchant_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantDO extends BaseDO {

    /**
     * 商家ID
     */
    @TableId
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
     * 店主会员用户ID
     */
    private Long ownerUserId;

}