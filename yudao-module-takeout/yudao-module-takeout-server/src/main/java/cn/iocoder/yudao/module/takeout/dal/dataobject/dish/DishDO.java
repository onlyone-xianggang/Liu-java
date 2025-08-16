package cn.iocoder.yudao.module.takeout.dal.dataobject.dish;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 外卖菜品 DO
 *
 * @author 芋道源码
 */
@TableName("takeout_dish")
@KeySequence("takeout_dish_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DishDO extends BaseDO {

    /**
     * 菜品ID
     */
    @TableId
    private Long id;

    /**
     * 关联商家ID
     */
    private Long merchantId;

    /**
     * 所属商家菜系ID
     */
    private Long merchantCuisineId;

    /**
     * 饮品分类ID（饮品专用）
     */
    private Long beverageCategoryId;

    /**
     * 菜品名称
     */
    private String name;

    /**
     * 封面图URL数组（JSON格式）
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> coverImages;

    /**
     * 菜品描述
     */
    private String description;

    // ========== 菜品价格体系（仅菜品使用，单位：分） ==========

    /**
     * 一格价格
     */
    private Integer framePrice;

    /**
     * 一格材料用量（克）
     */
    private Integer framePortion;

    /**
     * 小份价格
     */
    private Integer smallPortionPrice;

    /**
     * 小份材料用量（克）
     */
    private Integer smallPortion;

    /**
     * 标准价格
     */
    private Integer standardPrice;

    /**
     * 标准份材料用量（克）
     */
    private Integer standardPortion;

    // ========== 饮品价格体系（仅饮品使用，单位：分） ==========

    /**
     * 饮品价格
     */
    private Integer beveragePrice;

    /**
     * 饮品规格
     */
    private String beverageSpecification;

    // ========== 通用字段 ==========

    /**
     * 折扣价（单位：分）
     */
    private Integer discountPrice;

    /**
     * 每百克热量值
     */
    @TableField("heat_per_100g")
    private Integer heatPer100g;

    /**
     * 温馨提示
     */
    private String tips;

    /**
     * 销售时段（1午餐/2晚餐/3全天）
     */
    private Integer salesCycle;

    /**
     * 日库存量
     */
    private Integer dailyStock;

    /**
     * 累计销量
     */
    private Integer cumulativeSales;

    /**
     * 月销售量
     */
    private Integer monthlySales;

    /**
     * 菜品分类（1普通/2推荐/3精选）
     */
    private Integer category;

    /**
     * 状态（0草稿/1上架/2下架）
     */
    private Integer status;

    /**
     * 平均评分（0-5分）
     */
    private BigDecimal rating;

    /**
     * 评分次数
     */
    private Integer ratingCount;

    /**
     * 最近评分时间
     */
    private LocalDateTime lastRatedAt;

    /**
     * 缓存评分统计（JSON格式）
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, String> cachedRating;

    /**
     * 点赞数量
     */
    private Integer likeCount;

    /**
     * 踩数量
     */
    private Integer dislikeCount;

    /**
     * 平均评分（1.00-5.00分）
     */
    private BigDecimal averageRating;

}