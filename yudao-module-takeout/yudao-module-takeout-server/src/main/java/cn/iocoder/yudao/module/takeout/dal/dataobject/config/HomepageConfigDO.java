package cn.iocoder.yudao.module.takeout.dal.dataobject.config;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import cn.iocoder.yudao.module.takeout.framework.mybatis.JsonTypeHandler;
import lombok.*;

import java.util.Map;

/**
 * 首页配置 DO
 *
 * @author 芋道源码
 */
@TableName(value = "takeout_homepage_config", autoResultMap = true)
@KeySequence("takeout_homepage_config_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HomepageConfigDO extends BaseDO {

    /**
     * 配置ID
     */
    @TableId
    private Long id;
    /**
     * 关联商家ID
     */
    private Long merchantId;
    /**
     * 配置类型（1轮播图/2精选菜系/3推荐商品/4活动配置）
     */
    private Integer configType;
    /**
     * 配置数据（JSON格式）
     */
    @TableField(typeHandler = JsonTypeHandler.class)
    private Map<String, Object> configData;
    /**
     * 排序序号
     */
    private Integer sortOrder;
    /**
     * 状态（0禁用/1启用）
     */
    private Integer status;

}