package com.iteaj.iot.tools.db.sql;

import com.iteaj.iot.tools.annotation.*;
import com.iteaj.iot.tools.db.FieldMeta;
import com.iteaj.iot.tools.db.IdType;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * 基于注解的sql元数据
 * @see IotTable
 */
public abstract class SqlAnnotationMeta implements SqlMeta {

    private String insertSql;
    private String tableName;
    private Class<?> entityClass;
    private List<FieldMeta> fieldMetas;

    public SqlAnnotationMeta(Class<?> entityClass) {
        this.entityClass = entityClass;
        this.fieldMetas = new ArrayList<>();
        this.resolveEntityTypeToMetas(entityClass);
        this.insertSql = this.resolveInsertSql();
    }

    public SqlAnnotationMeta(String tableName, List<FieldMeta> fieldMetas) {
        this.tableName = tableName;
        this.fieldMetas = fieldMetas;
        this.insertSql = this.resolveInsertSql();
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

                IotTableId fieldId = item.getAnnotation(IotTableId.class);
                if(fieldId != null) {
                    fieldMetas.add(0, new IotTableIdMeta(fieldId, item));
                }

                IotField field = item.getAnnotation(IotField.class);
                if(field != null) {
                    fieldMetas.add(new IotFieldMeta(field, item));
                }
            }
        }
    }

    protected String resolveInsertSql() {
        StringBuilder sb = new StringBuilder("insert into ")
                .append(this.getTableName()).append('(');

        this.fieldMetas.forEach(meta -> {
            sb.append(meta.getName()).append(',');
        });

        // 删除最后一个逗号
        sb.deleteCharAt(sb.length() - 1).append(") values (");
        this.fieldMetas.forEach(meta -> {
            sb.append('?').append(',');
        });

        return sb.deleteCharAt(sb.length() - 1).append(')').toString();
    }

    @Override
    public String getId() {
        return null;
    }

    @Override
    public IdType getType() {
        return null;
    }

    @Override
    public String getStatement() {
        return insertSql;
    }

    @Override
    public String getStatement(int size) {
        return null;
    }

    @Override
    public String getTableName() {
        return tableName;
    }

    @Override
    public List<FieldMeta> getFieldMetas() {
        return fieldMetas;
    }

    public Class<?> getEntityClass() {
        return entityClass;
    }
}
