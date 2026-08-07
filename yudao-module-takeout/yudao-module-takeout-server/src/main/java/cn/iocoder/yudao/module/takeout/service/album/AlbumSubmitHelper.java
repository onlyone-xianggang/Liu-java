package cn.iocoder.yudao.module.takeout.service.album;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;

import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.ALBUM_TITLE_IMG_INVALID;

/**
 * 食材/环境相册提交校验
 */
public final class AlbumSubmitHelper {

    private AlbumSubmitHelper() {
    }

    public static List<String> normalize(List<String> raw) {
        List<String> out = new ArrayList<>();
        if (raw == null) {
            return out;
        }
        for (String s : raw) {
            if (StrUtil.isNotBlank(s)) {
                out.add(s.trim());
            }
        }
        return out;
    }

    public static void validatePairs(List<String> titles, List<String> images) {
        if (CollUtil.isEmpty(titles) || CollUtil.isEmpty(images) || titles.size() != images.size()) {
            throw exception(ALBUM_TITLE_IMG_INVALID);
        }
    }

}
