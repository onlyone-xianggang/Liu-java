package cn.iocoder.yudao.module.takeout.controller.app.album;

import cn.iocoder.yudao.module.takeout.controller.app.album.vo.AppAlbumRespVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.ingredient.IngredientAlbumDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.shopenv.ShopEnvAlbumDO;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class AlbumConvert {

    private static final DateTimeFormatter CREATE_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private AlbumConvert() {
    }

    public static AppAlbumRespVO fromIngredient(IngredientAlbumDO row) {
        if (row == null) {
            return null;
        }
        AppAlbumRespVO vo = new AppAlbumRespVO();
        vo.setId(row.getId());
        vo.setMerchantId(row.getMerchantId());
        vo.setTitle(row.getTitles());
        vo.setImg(row.getImages());
        vo.setCreateTime(formatCreateTime(row.getCreateTime()));
        return vo;
    }

    public static AppAlbumRespVO fromShopEnv(ShopEnvAlbumDO row) {
        if (row == null) {
            return null;
        }
        AppAlbumRespVO vo = new AppAlbumRespVO();
        vo.setId(row.getId());
        vo.setMerchantId(row.getMerchantId());
        vo.setTitle(row.getTitles());
        vo.setImg(row.getImages());
        vo.setCreateTime(formatCreateTime(row.getCreateTime()));
        return vo;
    }

    private static String formatCreateTime(LocalDateTime time) {
        return time == null ? null : CREATE_TIME_FMT.format(time);
    }

}
