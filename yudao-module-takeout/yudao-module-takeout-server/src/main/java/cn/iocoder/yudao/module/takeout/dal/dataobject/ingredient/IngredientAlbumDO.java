package cn.iocoder.yudao.module.takeout.dal.dataobject.ingredient;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.util.List;

/**
 * 每日食材提交快照 DO（append-only）
 */
@TableName(value = "takeout_ingredient_album", autoResultMap = true)
@KeySequence("takeout_ingredient_album_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IngredientAlbumDO extends BaseDO {

    @TableId
    private Long id;

    private Long merchantId;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> titles;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> images;

    private Integer status;

}
