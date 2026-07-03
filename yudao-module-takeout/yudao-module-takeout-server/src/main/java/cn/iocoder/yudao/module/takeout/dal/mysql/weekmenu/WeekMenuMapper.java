package cn.iocoder.yudao.module.takeout.dal.mysql.weekmenu;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.controller.admin.weekmenu.vo.WeekMenuPageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.weekmenu.WeekMenuDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface WeekMenuMapper extends BaseMapperX<WeekMenuDO> {

    default List<WeekMenuDO> selectListByMerchantId(Long merchantId) {
        return selectList(new LambdaQueryWrapperX<WeekMenuDO>()
                .eq(WeekMenuDO::getMerchantId, merchantId)
                .eq(WeekMenuDO::getStatus, 1)
                .orderByAsc(WeekMenuDO::getDayOfWeek));
    }

    default List<WeekMenuDO> selectAdminListByMerchantId(Long merchantId) {
        return selectList(new LambdaQueryWrapperX<WeekMenuDO>()
                .eq(WeekMenuDO::getMerchantId, merchantId)
                .orderByAsc(WeekMenuDO::getDayOfWeek));
    }

    default WeekMenuDO selectByMerchantAndDay(Long merchantId, Integer dayOfWeek) {
        return selectOne(new LambdaQueryWrapperX<WeekMenuDO>()
                .eq(WeekMenuDO::getMerchantId, merchantId)
                .eq(WeekMenuDO::getDayOfWeek, dayOfWeek));
    }

    default PageResult<WeekMenuDO> selectPage(WeekMenuPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WeekMenuDO>()
                .eqIfPresent(WeekMenuDO::getMerchantId, reqVO.getMerchantId())
                .eqIfPresent(WeekMenuDO::getDayOfWeek, reqVO.getDayOfWeek())
                .eqIfPresent(WeekMenuDO::getStatus, reqVO.getStatus())
                .orderByAsc(WeekMenuDO::getMerchantId)
                .orderByAsc(WeekMenuDO::getDayOfWeek));
    }

}
