package cn.iocoder.yudao.module.takeout.framework.mybatis;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

/**
 * 自定义JSON类型处理器，专门用于处理MySQL JSON字段
 * 
 * @author 芋道源码
 */
@Slf4j
@MappedTypes({Map.class})
@MappedJdbcTypes({JdbcType.VARCHAR, JdbcType.LONGVARCHAR, JdbcType.CLOB})
public class JsonTypeHandler extends BaseTypeHandler<Map<String, Object>> {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final TypeReference<Map<String, Object>> TYPE_REFERENCE = 
        new TypeReference<Map<String, Object>>() {};

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, Map<String, Object> parameter, JdbcType jdbcType) throws SQLException {
        try {
            String json = OBJECT_MAPPER.writeValueAsString(parameter);
            ps.setString(i, json);
        } catch (JsonProcessingException e) {
            log.error("JSON序列化失败: {}", parameter, e);
            throw new SQLException("JSON序列化失败", e);
        }
    }

    @Override
    public Map<String, Object> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String json = rs.getString(columnName);
        return parseJson(json, columnName);
    }

    @Override
    public Map<String, Object> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String json = rs.getString(columnIndex);
        return parseJson(json, "columnIndex:" + columnIndex);
    }

    @Override
    public Map<String, Object> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String json = cs.getString(columnIndex);
        return parseJson(json, "callableColumnIndex:" + columnIndex);
    }

    /**
     * 解析JSON字符串为Map对象
     */
    private Map<String, Object> parseJson(String json, String source) {
        if (json == null || json.trim().isEmpty()) {
            log.debug("JSON字符串为空，来源: {}", source);
            return null;
        }
        
        try {
            Map<String, Object> result = OBJECT_MAPPER.readValue(json, TYPE_REFERENCE);
            log.debug("JSON解析成功，来源: {}, 结果: {}", source, result);
            return result;
        } catch (JsonProcessingException e) {
            log.error("JSON反序列化失败，来源: {}, JSON内容: {}", source, json, e);
            // 不抛异常，返回null，让业务层处理
            return null;
        }
    }
}
