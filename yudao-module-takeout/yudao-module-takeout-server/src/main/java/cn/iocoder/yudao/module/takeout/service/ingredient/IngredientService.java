package cn.iocoder.yudao.module.takeout.service.ingredient;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.ingredient.vo.IngredientPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.ingredient.vo.IngredientSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.ingredient.IngredientDO;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 每日食材 Service 接口
 */
public interface IngredientService {

    Long createIngredient(@Valid IngredientSaveReqVO createReqVO);

    void updateIngredient(@Valid IngredientSaveReqVO updateReqVO);

    void deleteIngredient(Long id);

    IngredientDO getIngredient(Long id);

    PageResult<IngredientDO> getIngredientPage(IngredientPageReqVO pageReqVO);

    List<IngredientDO> getIngredientListByMerchantId(Long merchantId);

    /**
     * 首页展示：仅今日创建且启用的食材
     */
    List<IngredientDO> getTodayIngredientList(Long merchantId);

    void updateIngredientStatus(Long id, Integer status);

    void validateIngredientExists(Long id);

}
