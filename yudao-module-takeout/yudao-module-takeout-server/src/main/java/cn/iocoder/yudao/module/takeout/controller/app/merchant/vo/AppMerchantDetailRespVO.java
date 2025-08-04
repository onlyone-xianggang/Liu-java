package cn.iocoder.yudao.module.takeout.controller.app.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "用户 App - 商家详情 Response VO")
@Data
public class AppMerchantDetailRespVO {

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "商家名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "川味餐厅")
    private String name;

    @Schema(description = "省份", example = "北京市")
    private String province;

    @Schema(description = "城市", example = "北京市")
    private String city;

    @Schema(description = "区县", example = "海淀区")
    private String district;

    @Schema(description = "详细地址", example = "中关村大街1号")
    private String addressDetail;

    @Schema(description = "纬度", example = "39.908860")
    private BigDecimal latitude;

    @Schema(description = "经度", example = "116.397390")
    private BigDecimal longitude;

    @Schema(description = "联系电话", example = "010-12345678")
    private String contactPhone;

    @Schema(description = "营业状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer businessStatus;

    @Schema(description = "距离（公里）", example = "2.5")
    private Double distance;

    @Schema(description = "多媒体内容列表")
    private List<MediaInfo> mediaList;

    @Schema(description = "推荐菜品列表")
    private List<DishInfo> recommendedDishes;

    @Schema(description = "多媒体信息")
    @Data
    public static class MediaInfo {

        @Schema(description = "媒体ID", example = "1")
        private Long id;

        @Schema(description = "媒体类型", example = "1")
        private Integer mediaType;

        @Schema(description = "资源URL", example = "https://www.iocoder.cn/media.jpg")
        private String mediaUrl;

        @Schema(description = "缩略图URL", example = "https://www.iocoder.cn/thumbnail.jpg")
        private String thumbnailUrl;

        @Schema(description = "媒体标题", example = "厨房展示")
        private String title;

        @Schema(description = "描述内容", example = "展示我们的厨房环境")
        private String description;

        @Schema(description = "排序序号", example = "1")
        private Integer sortOrder;

        @Schema(description = "视频时长（秒）", example = "120")
        private Integer duration;

        @Schema(description = "直播状态", example = "0")
        private Integer liveStatus;

        @Schema(description = "直播计划开始时间")
        private LocalDateTime scheduledStart;

        @Schema(description = "直播计划结束时间")
        private LocalDateTime scheduledEnd;

    }

    @Schema(description = "菜品信息")
    @Data
    public static class DishInfo {

        @Schema(description = "菜品ID", example = "1")
        private Long id;

        @Schema(description = "菜品名称", example = "宫保鸡丁")
        private String name;

        @Schema(description = "封面图URL", example = "https://www.iocoder.cn/dish.jpg")
        private String coverImage;

        @Schema(description = "描述", example = "经典川菜，香辣下饭")
        private String description;

        @Schema(description = "标准价格（分）", example = "2800")
        private Integer standardPrice;

        @Schema(description = "折扣价（分）", example = "2500")
        private Integer discountPrice;

        @Schema(description = "平均评分", example = "4.5")
        private BigDecimal rating;

        @Schema(description = "月销售量", example = "128")
        private Integer monthlySales;

        @Schema(description = "菜品分类", example = "2")
        private Integer category;

    }

}