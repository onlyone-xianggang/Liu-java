package cn.iocoder.yudao.module.takeout.util;

import cn.iocoder.yudao.module.takeout.controller.app.config.vo.AppCarouselRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo.AppShopkeeperCarouselItemReqVO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 轮播图配置解析与序列化（takeout_config.config_key=carousel）
 */
@Slf4j
public final class TakeoutCarouselConfigUtils {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private TakeoutCarouselConfigUtils() {
    }

    public static List<AppCarouselRespVO> parse(String configValue) {
        if (configValue == null || configValue.isBlank()) {
            return List.of();
        }
        try {
            List<Map<String, Object>> items = OBJECT_MAPPER.readValue(configValue, new TypeReference<>() {});
            List<AppCarouselRespVO> result = new ArrayList<>();
            for (int i = 0; i < items.size(); i++) {
                Map<String, Object> item = items.get(i);
                AppCarouselRespVO vo = new AppCarouselRespVO();
                vo.setId((long) (i + 1));
                vo.setTitle(readString(item, "title", "轮播图"));
                vo.setImageUrl(readString(item, "img", readString(item, "imageUrl", "")));
                vo.setLinkUrl(readString(item, "link", readString(item, "linkUrl", "")));
                vo.setLinkType(1);
                Object sort = item.get("sort");
                vo.setSortOrder(sort instanceof Number ? ((Number) sort).intValue() : i + 1);
                if (vo.getImageUrl() != null && !vo.getImageUrl().isBlank()) {
                    result.add(vo);
                }
            }
            return result;
        } catch (Exception e) {
            log.warn("解析轮播配置失败: {}", configValue, e);
            return List.of();
        }
    }

    public static String stringify(List<AppShopkeeperCarouselItemReqVO> slides) {
        List<Map<String, Object>> items = new ArrayList<>();
        for (int i = 0; i < slides.size(); i++) {
            AppShopkeeperCarouselItemReqVO slide = slides.get(i);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("title", slide.getTitle() != null && !slide.getTitle().isBlank() ? slide.getTitle() : "轮播图");
            item.put("img", slide.getImg());
            item.put("link", slide.getLink() != null && !slide.getLink().isBlank() ? slide.getLink() : "/pages/main/menu");
            item.put("sort", slide.getSort() != null ? slide.getSort() : i + 1);
            items.add(item);
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(items);
        } catch (Exception e) {
            throw new IllegalArgumentException("轮播图配置序列化失败", e);
        }
    }

    private static String readString(Map<String, Object> item, String key, String defaultValue) {
        Object value = item.get(key);
        return value != null ? value.toString() : defaultValue;
    }

}
