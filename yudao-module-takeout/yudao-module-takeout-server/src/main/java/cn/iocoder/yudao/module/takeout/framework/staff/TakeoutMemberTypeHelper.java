package cn.iocoder.yudao.module.takeout.framework.staff;

import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.member.enums.MemberTypeEnum;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.STAFF_PERMISSION_DENIED;

/**
 * 餐饮岗位权限校验（member_type）
 */
@Component
public class TakeoutMemberTypeHelper {

    @Resource
    private MemberUserApi memberUserApi;

    public Integer getMemberType(Long userId) {
        MemberUserRespDTO user = memberUserApi.getUser(userId).getCheckedData();
        if (user == null || user.getMemberType() == null) {
            return MemberTypeEnum.DEFAULT_TYPE;
        }
        return user.getMemberType();
    }

    public void requireOwner(Long userId) {
        if (!MemberTypeEnum.isOwner(getMemberType(userId))) {
            throw exception(STAFF_PERMISSION_DENIED);
        }
    }

    public void requireCourier(Long userId) {
        if (!MemberTypeEnum.isCourier(getMemberType(userId))) {
            throw exception(STAFF_PERMISSION_DENIED);
        }
    }

    public void requireStaff(Long userId) {
        if (!MemberTypeEnum.isStaff(getMemberType(userId))) {
            throw exception(STAFF_PERMISSION_DENIED);
        }
    }

}
