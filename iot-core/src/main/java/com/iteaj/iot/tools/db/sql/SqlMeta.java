package com.iteaj.iot.tools.db.sql;

import com.iteaj.iot.tools.db.DBMeta;
import com.iteaj.iot.tools.db.FieldMeta;
import com.iteaj.iot.tools.db.IotMapEntity;
import org.springframework.jdbc.core.SqlParameterValue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 居于sql的数据存储元信息
 */
public interface SqlMeta extends DBMeta {

    @Override
    List<SqlParameterValue> getParams(Object entity);

    default List<SqlParameterValue> resolveMapEntityParams(Map mapEntity) {
        List<? extends FieldMeta> fieldMetas = getFieldMetas();
        List<SqlParameterValue> parameterValues = new ArrayList<>();
        fieldMetas.forEach(item -> {
            Object value = mapEntity.get(item.getName());
            parameterValues.add(new SqlParameterValue(item.getType(), value));
        });

        return parameterValues;
    }
}
