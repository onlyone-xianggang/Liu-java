package cn.iocoder.yudao.module.takeout.controller.app.cart.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "用户 App - 购物车列表 Response VO")
@Data
public class AppCartListRespVO {

    @Schema(description = "有效商品列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<AppCartRespVO> validList;

    @Schema(description = "失效商品列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<AppCartRespVO> invalidList;

    @Schema(description = "商品总数量", example = "5")
    private Integer totalCount;

    @Schema(description = "选中商品数量", example = "3")
    private Integer selectedCount;

    @Schema(description = "选中商品总价（分）", example = "8500")
    private Integer selectedTotalPrice;

    // ========== 扩展方法 ==========

    public Integer getTotalCount() {
        if (totalCount != null) {
            return totalCount;
        }
        int count = 0;
        if (validList != null) {
            count += validList.stream().mapToInt(AppCartRespVO::getCount).sum();
        }
        if (invalidList != null) {
            count += invalidList.stream().mapToInt(AppCartRespVO::getCount).sum();
        }
        return count;
    }

    public Integer getSelectedCount() {
        if (selectedCount != null) {
            return selectedCount;
        }
        if (validList != null) {
            return validList.stream()
                    .filter(AppCartRespVO::getSelected)
                    .mapToInt(AppCartRespVO::getCount)
                    .sum();
        }
        return 0;
    }

    public Integer getSelectedTotalPrice() {
        if (selectedTotalPrice != null) {
            return selectedTotalPrice;
        }
        if (validList != null) {
            return validList.stream()
                    .filter(AppCartRespVO::getSelected)
                    .mapToInt(AppCartRespVO::getSubtotal)
                    .sum();
        }
        return 0;
    }

}