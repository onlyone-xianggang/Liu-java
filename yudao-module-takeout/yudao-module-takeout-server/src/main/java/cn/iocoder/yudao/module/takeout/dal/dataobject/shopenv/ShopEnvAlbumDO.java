package cn.iocoder.yudao.module.takeout.dal.dataobject.shopenv;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.util.List;

/**
 * 店铺环境提交快照 DO（append-only）
 */
@TableName(value = "takeout_shop_env_album", autoResultMap = true)
@KeySequence("takeout_shop_env_album_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShopEnvAlbumDO extends BaseDO {

    @TableId
    private Long id;

    private Long merchantId;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> titles;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> images;

    private Integer status;

}
