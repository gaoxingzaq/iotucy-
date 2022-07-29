package com.iteaj.iot.taos;

import com.iteaj.iot.tools.annotation.*;
import com.iteaj.iot.tools.db.FieldMeta;
import com.iteaj.iot.tools.db.IotMapEntity;
import com.iteaj.iot.tools.db.TableFieldMapper;
import com.iteaj.iot.tools.db.sql.SqlMeta;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.jdbc.core.SqlParameterValue;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ReflectionUtils;
import org.springframework.util.StringUtils;

import java.lang.reflect.Field;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TaosSqlMeta implements SqlMeta {

    private STable sTable;

    /**
     * 数据表表名 支持使用SpEL表达式
     * @see STable#table()
     */
    private String dataTableName;

    /**
     * 超级表表名
     */
    private String sTableName;

    private String insertSql;

    private String paramSql;

    private Class<?> entityClass;

    private String tagInsertSql;

    private String tagParamSql;

    private TagsResolver tagsResolver;

    private List<FieldMeta> tags = new ArrayList<>();
    private List<FieldMeta> fields = new ArrayList<>();

    private static SqlParameterValue NULL = new SqlParameterValue(Types.NULL, null);

    /**
     * 使用注解生成元数据
     * @see STable
     * @see #resolve(BeanFactory)
     * @param entityClass
     */
    public TaosSqlMeta(Class<?> entityClass) {
        this.entityClass = entityClass;
    }

    /**
     * 自定义元数据, 不支持用自动创建数据表
     * @param dataTableName 数据表表名 支持使用SpEL表达式
     * @param fieldMetas
     */
    public TaosSqlMeta(String dataTableName, List<FieldMeta> fieldMetas) {
        this(dataTableName, fieldMetas, null, null);
    }

    /**
     * 自定义元数据, 不支持用自动创建数据表
     * @param dataTableName 数据表表名 支持使用SpEL表达式
     * @param fieldMetas
     * @param tagMetas
     * @param resolver
     */
    public TaosSqlMeta(String dataTableName, List<FieldMeta> fieldMetas, List<FieldMeta> tagMetas, TagsResolver resolver) {
        this.tags = tagMetas;
        this.fields = fieldMetas;
        this.tagsResolver = resolver;
        this.dataTableName = dataTableName;
        this.handleSqlStatement();
    }

    /**
     * 自定义元数据 自动创建数据表
     * @param stableName 超级表表名
     * @param dataTableName 支持使用SpEL表达式
     * @param fieldMetas
     */
    public TaosSqlMeta(String stableName, String dataTableName, List<FieldMeta> fieldMetas) {
        this(stableName, dataTableName, fieldMetas, null, null);
    }

    /**
     * 自定义元数据 自动创建数据表
     * @param stableName 超级表表名
     * @param dataTableName 支持使用SpEL表达式
     * @param fieldMetas
     * @param tagMetas
     * @param resolver
     */
    public TaosSqlMeta(String stableName, String dataTableName, List<FieldMeta> fieldMetas, List<FieldMeta> tagMetas, TagsResolver resolver) {
        this.tags = tagMetas;
        this.fields = fieldMetas;
        this.tagsResolver = resolver;
        this.sTableName = stableName;
        this.dataTableName = dataTableName;
        this.handleSqlStatement();
    }

    protected TaosSqlMeta resolve(BeanFactory factory) {
        this.sTable = entityClass.getAnnotation(STable.class);
        if(this.sTable == null) return null;

        this.sTableName = this.sTable.value();
        this.dataTableName = this.sTable.table();

        if(!StringUtils.hasText(this.dataTableName)) {
            throw new TaosException("数据表名必填[STable#table()]");
        }

        Field[] declaredFields = entityClass.getDeclaredFields();
        for(Field item : declaredFields) {
            if(!item.isAccessible()) {
                item.setAccessible(true);
            }

            IotField field = item.getAnnotation(IotField.class);
            if(field != null) {
                fields.add(new IotFieldMeta(field, item));
            }

            IotTag iotTag = item.getAnnotation(IotTag.class);
            if(iotTag != null) {
                tags.add(new IotTagMeta(iotTag, item));
            }
        }

        // 使用超级表
        if(this.sTable.using() && !CollectionUtils.isEmpty(this.tags)) {
            if(this.sTable.tagsResolver() == null) {
                throw new TaosException("["+entityClass.getSimpleName()+"]请在STable里指定TagsResolver");
            } else {
                this.tagsResolver = factory.getBean(this.sTable.tagsResolver(), TagsResolver.class);
            }
        }

        return this.handleSqlStatement();
    }

    protected TaosSqlMeta handleSqlStatement() {
        this.paramSql = "("+this.fields.stream().map(item -> "?").collect(Collectors.joining(","))+")";
        this.insertSql = "(" + this.fields.stream().map(item -> item.getName()).collect(Collectors.joining(","))+")";

        if(this.sTable.using() || StringUtils.hasText(this.sTableName)) {
            if(!CollectionUtils.isEmpty(this.tags)) {
                this.tagInsertSql = "USING " + sTable.value() + " (" + tags.stream().map(item -> item.getName()).collect(Collectors.joining(",")) + ")";
                this.tagParamSql = "(" + this.tags.stream().map(item -> "?").collect(Collectors.joining(",")) + ")";
            } else {
                throw new TaosException("["+entityClass.getSimpleName()+"]使用超级表创建子表必须指定对应的Tags[STable#tags()]");
            }
        }

        return this;
    }

    /**
     * 超级表表名
     * @return
     */
    @Override
    public String getTableName() {
        return this.sTableName;
    }

    @Override
    public List<? extends FieldMeta> getFieldMetas() {
        return fields;
    }

    public List<SqlParameterValue> getParams(Object entity) {
        if(entity instanceof Map) {
            return resolveMapEntityParams((Map) entity);
        } else {
            IotFieldMeta fieldMeta;
            List<SqlParameterValue> parameterValue = new ArrayList<>();

            for (int i=0; i<this.fields.size(); i++) {
                fieldMeta = (IotFieldMeta) this.fields.get(i);
                SqlParameterValue value = getValue(entity, fieldMeta.getField());
                parameterValue.add(value);
            }

            return parameterValue;
        }
    }

    public List<SqlParameterValue> getTagParams(String tableName) {
        List<SqlParameterValue> params = new ArrayList<>();
        if(!CollectionUtils.isEmpty(this.tags)) {
            this.tags.forEach(item -> {
                Object tagValue = this.tagsResolver.resolve(tableName, item.getName());
                if(tagValue != null) {
                    params.add(new SqlParameterValue(item.getType(), tagValue));
                } else {
                    params.add(NULL);
                }
            });
        }

        return params;
    }

    private SqlParameterValue getValue(Object entity, Field field) {
        Object value = ReflectionUtils.getField(field, entity);
        int sqlType = TableFieldMapper.valueToTableType(value);
        return new SqlParameterValue(sqlType, value);
    }

    public String getInsertSql() {
        return insertSql;
    }

    public String getParamSql() {
        return paramSql;
    }

    public Class<?> getEntityClass() {
        return entityClass;
    }

    public STable getsTable() {
        return sTable;
    }

    public TagsResolver getTagsResolver() {
        return tagsResolver;
    }

    public List<FieldMeta> getTags() {
        return tags;
    }

    public List<FieldMeta> getFields() {
        return fields;
    }

    public String getTagInsertSql() {
        return tagInsertSql;
    }

    public void setTagInsertSql(String tagInsertSql) {
        this.tagInsertSql = tagInsertSql;
    }

    public String getTagParamSql() {
        return tagParamSql;
    }

    public void setTagParamSql(String tagParamSql) {
        this.tagParamSql = tagParamSql;
    }

    public String getDataTableName() {
        return dataTableName;
    }
}
