package com.iteaj.iot.tools.db.sql;

import com.iteaj.iot.tools.annotation.IotField;
import com.iteaj.iot.tools.annotation.IotFieldMeta;
import com.iteaj.iot.tools.annotation.IotTable;
import com.iteaj.iot.tools.db.FieldMeta;
import com.iteaj.iot.tools.db.TableFieldMapper;
import org.springframework.jdbc.core.SqlParameterValue;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 基于注解的sql元数据
 * @see IotTable
 */
public abstract class SqlAnnotationMeta implements SqlMeta {

    private String tableName;
    private Class<?> entityClass;
    private List<FieldMeta> fieldMetas = new ArrayList<>();

    public SqlAnnotationMeta(Class<?> entityClass) {
        this.entityClass = entityClass;
        this.resolveEntityTypeToMetas(entityClass);
    }

    public SqlAnnotationMeta(String tableName, List<FieldMeta> fieldMetas) {
        this.tableName = tableName;
        this.fieldMetas = fieldMetas;
    }

    protected void resolveEntityTypeToMetas(Class<?> entityClass) {
        IotTable table = entityClass.getAnnotation(IotTable.class);
        if(table == null) {
            throw new IllegalArgumentException("类["+entityClass.getSimpleName()+"]必须包含注解["+IotTable.class.getSimpleName()+"]");
        }

        this.tableName = table.value();
        Field[] fields = entityClass.getDeclaredFields();
        if(fields != null) {
            for (Field item : fields) {
                if(!item.isAccessible()) {
                    item.setAccessible(true);
                }

                IotField field = item.getAnnotation(IotField.class);
                if(field != null) {
                    fieldMetas.add(new IotFieldMeta(field, item));
                }
            }
        }
    }

    public List<SqlParameterValue> getParams(Object entity) {
        if(entity instanceof Map) {
            return resolveMapEntityParams((Map) entity);
        } else {
            IotFieldMeta fieldMeta;
            List<SqlParameterValue> parameterValue = new ArrayList<>();

            for (int i=0; i< this.getFieldMetas().size(); i++) {
                fieldMeta = (IotFieldMeta) this.getFieldMetas().get(i);
                Object value = ReflectionUtils.getField(fieldMeta.getField(), entity);
                int sqlType = TableFieldMapper.valueToTableType(value);
                parameterValue.add(new SqlParameterValue(sqlType, value));
            }

            return parameterValue;
        }
    }

    @Override
    public String getTableName() {
        return tableName;
    }

    @Override
    public List<? extends FieldMeta> getFieldMetas() {
        return fieldMetas;
    }

    public Class<?> getEntityClass() {
        return entityClass;
    }
}
