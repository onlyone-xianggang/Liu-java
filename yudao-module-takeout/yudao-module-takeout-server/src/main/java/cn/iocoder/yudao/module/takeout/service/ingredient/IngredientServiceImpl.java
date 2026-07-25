package cn.iocoder.yudao.module.takeout.service.ingredient;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.ingredient.vo.IngredientPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.ingredient.vo.IngredientSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.ingredient.IngredientDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.ingredient.IngredientMapper;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.INGREDIENT_NOT_EXISTS;

@Service
@Validated
public class IngredientServiceImpl implements IngredientService {

    @Resource
    private IngredientMapper ingredientMapper;

    @Resource
    private MerchantService merchantService;

    @Override
    public Long createIngredient(@Valid IngredientSaveReqVO createReqVO) {
        merchantService.validateMerchantExists(createReqVO.getMerchantId());

        IngredientDO ingredient = IngredientDO.builder()
                .merchantId(createReqVO.getMerchantId())
                .imageUrl(createReqVO.getImageUrl())
                .description(createReqVO.getDescription())
                .photoDate(createReqVO.getPhotoDate() != null ? createReqVO.getPhotoDate() : LocalDate.now())
                .status(createReqVO.getStatus())
                .sortOrder(createReqVO.getSortOrder() != null ? createReqVO.getSortOrder() : 0)
                .build();
        ingredientMapper.insert(ingredient);
        return ingredient.getId();
    }

    @Override
    public void updateIngredient(@Valid IngredientSaveReqVO updateReqVO) {
        validateIngredientExists(updateReqVO.getId());
        merchantService.validateMerchantExists(updateReqVO.getMerchantId());

        IngredientDO updateObj = IngredientDO.builder()
                .id(updateReqVO.getId())
                .merchantId(updateReqVO.getMerchantId())
                .imageUrl(updateReqVO.getImageUrl())
                .description(updateReqVO.getDescription())
                .photoDate(updateReqVO.getPhotoDate() != null ? updateReqVO.getPhotoDate() : LocalDate.now())
                .status(updateReqVO.getStatus())
                .sortOrder(updateReqVO.getSortOrder() != null ? updateReqVO.getSortOrder() : 0)
                .build();
        ingredientMapper.updateById(updateObj);
    }

    @Override
    public void deleteIngredient(Long id) {
        validateIngredientExists(id);
        ingredientMapper.deleteById(id);
    }

    @Override
    public IngredientDO getIngredient(Long id) {
        return ingredientMapper.selectById(id);
    }

    @Override
    public PageResult<IngredientDO> getIngredientPage(IngredientPageReqVO pageReqVO) {
        return ingredientMapper.selectPage(pageReqVO);
    }

    @Override
    public List<IngredientDO> getIngredientListByMerchantId(Long merchantId) {
        return ingredientMapper.selectListByMerchantId(merchantId);
    }

    @Override
    public List<IngredientDO> getTodayIngredientList(Long merchantId) {
        return ingredientMapper.selectTodayCreatedList(merchantId);
    }

    @Override
    public void updateIngredientStatus(Long id, Integer status) {
        validateIngredientExists(id);
        IngredientDO updateObj = IngredientDO.builder()
                .id(id)
                .status(status)
                .build();
        ingredientMapper.updateById(updateObj);
    }

    @Override
    public void validateIngredientExists(Long id) {
        if (ingredientMapper.selectById(id) == null) {
            throw exception(INGREDIENT_NOT_EXISTS);
        }
    }

}
