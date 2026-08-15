package cn.iocoder.yudao.module.takeout.service.lunchbox;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo.AppShopkeeperLunchBoxSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.dish.DishDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lunchbox.LunchBoxDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.dish.DishMapper;
import cn.iocoder.yudao.module.takeout.dal.mysql.lunchbox.LunchBoxMapper;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.*;

@Service
@Validated
public class LunchBoxServiceImpl implements LunchBoxService {

    @Resource
    private LunchBoxMapper lunchBoxMapper;
    @Resource
    private DishMapper dishMapper;
    @Resource
    private MerchantService merchantService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createLunchBox(AppShopkeeperLunchBoxSaveReqVO createReqVO) {
        merchantService.validateMerchantExists(createReqVO.getMerchantId());
        LunchBoxDO box = BeanUtils.toBean(createReqVO, LunchBoxDO.class);
        if (box.getTips() == null) {
            box.setTips("");
        }
        if (box.getIsMicrowave() == null) {
            box.setIsMicrowave(0);
        }
        if (box.getStatus() == null) {
            box.setStatus(1);
        }
        if (box.getSortOrder() == null) {
            box.setSortOrder(0);
        }
        lunchBoxMapper.insert(box);

        if (createReqVO.getCopyFromLunchBoxId() != null) {
            copyMenu(createReqVO.getMerchantId(), createReqVO.getCopyFromLunchBoxId(), box.getId());
        }
        return box.getId();
    }

    @Override
    public void updateLunchBox(AppShopkeeperLunchBoxSaveReqVO updateReqVO) {
        LunchBoxDO existing = validateLunchBoxOwned(updateReqVO.getMerchantId(), updateReqVO.getId());
        LunchBoxDO update = BeanUtils.toBean(updateReqVO, LunchBoxDO.class);
        update.setId(existing.getId());
        if (update.getTips() == null) {
            update.setTips("");
        }
        lunchBoxMapper.updateById(update);
    }

    @Override
    public void updateLunchBoxStatus(Long id, Integer status) {
        LunchBoxDO existing = lunchBoxMapper.selectById(id);
        if (existing == null) {
            throw exception(LUNCH_BOX_NOT_EXISTS);
        }
        LunchBoxDO update = new LunchBoxDO();
        update.setId(id);
        update.setStatus(status);
        lunchBoxMapper.updateById(update);
    }

    @Override
    public void deleteLunchBox(Long id) {
        LunchBoxDO existing = lunchBoxMapper.selectById(id);
        if (existing == null) {
            throw exception(LUNCH_BOX_NOT_EXISTS);
        }
        Long dishCount = dishMapper.selectCount(new LambdaQueryWrapperX<DishDO>()
                .eq(DishDO::getLunchBoxId, id));
        if (dishCount != null && dishCount > 0) {
            throw exception(LUNCH_BOX_HAS_DISHES);
        }
        lunchBoxMapper.deleteById(id);
    }

    @Override
    public LunchBoxDO getLunchBox(Long id) {
        return lunchBoxMapper.selectById(id);
    }

    @Override
    public LunchBoxDO validateEnabledLunchBox(Long merchantId, Long lunchBoxId) {
        if (lunchBoxId == null) {
            throw exception(LUNCH_BOX_REQUIRED);
        }
        LunchBoxDO box = lunchBoxMapper.selectById(lunchBoxId);
        if (box == null || (merchantId != null && !merchantId.equals(box.getMerchantId()))) {
            throw exception(LUNCH_BOX_NOT_EXISTS);
        }
        if (box.getStatus() == null || box.getStatus() != 1) {
            throw exception(LUNCH_BOX_DISABLED);
        }
        return box;
    }

    @Override
    public LunchBoxDO validateLunchBoxOwned(Long merchantId, Long lunchBoxId) {
        if (lunchBoxId == null) {
            throw exception(LUNCH_BOX_REQUIRED);
        }
        LunchBoxDO box = lunchBoxMapper.selectById(lunchBoxId);
        if (box == null || (merchantId != null && !merchantId.equals(box.getMerchantId()))) {
            throw exception(LUNCH_BOX_NOT_EXISTS);
        }
        return box;
    }

    @Override
    public List<LunchBoxDO> getEnabledListByMerchantId(Long merchantId) {
        return lunchBoxMapper.selectEnabledListByMerchantId(merchantId);
    }

    @Override
    public List<LunchBoxDO> getListByMerchantId(Long merchantId) {
        return lunchBoxMapper.selectListByMerchantId(merchantId);
    }

    private void copyMenu(Long merchantId, Long fromLunchBoxId, Long toLunchBoxId) {
        LunchBoxDO source = validateLunchBoxOwned(merchantId, fromLunchBoxId);
        List<DishDO> sourceDishes = dishMapper.selectList(new LambdaQueryWrapperX<DishDO>()
                .eq(DishDO::getMerchantId, merchantId)
                .eq(DishDO::getLunchBoxId, source.getId())
                .in(DishDO::getProductType, 1, 2)
                .orderByAsc(DishDO::getSortOrder)
                .orderByAsc(DishDO::getId));
        if (CollUtil.isEmpty(sourceDishes)) {
            return;
        }
        for (DishDO src : sourceDishes) {
            DishDO copy = BeanUtils.toBean(src, DishDO.class);
            copy.setId(null);
            copy.setLunchBoxId(toLunchBoxId);
            copy.setCopiedFromDishId(src.getId());
            copy.setCumulativeSales(0);
            copy.setMonthlySales(0);
            copy.setLikeCount(0);
            copy.setDislikeCount(0);
            copy.setRating(null);
            copy.setRatingCount(0);
            copy.setAverageRating(null);
            copy.setLastRatedAt(null);
            copy.setCachedRating(null);
            dishMapper.insert(copy);
        }
    }

}
