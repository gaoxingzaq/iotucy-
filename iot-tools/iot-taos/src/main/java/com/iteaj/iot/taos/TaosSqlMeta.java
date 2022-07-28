package com.iteaj.iot.taos;

import com.iteaj.iot.tools.annotation.IotField;
import com.iteaj.iot.tools.annotation.IotFieldMeta;
import com.iteaj.iot.tools.annotation.IotTagMeta;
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
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class TaosSqlMeta implements SqlMeta {

    private STable sTable;

    private String insertSql;

    private String paramSql;

    private Class<?> entityClass;

    private String tagInsertSql;

    private String tagParamSql;

    private TagsResolver tagsResolver;

    private List<IotTagMeta> tags = new ArrayList<>();
    private List<IotFieldMeta> fields = new ArrayList<>();

    private static SqlParameterValue NULL = new SqlParameterValue(Types.NULL, null);

    public TaosSqlMeta(Class<?> entityClass) {
        this.entityClass = entityClass;
    }

    protected TaosSqlMeta resolve(BeanFactory factory) {
        this.sTable = entityClass.getAnnotation(STable.class);
        if(this.sTable == null) return null;

        if(this.sTable.tags().length > 0) {
            for (String tagName : this.sTable.tags()) {
                tags.add(new IotTagMeta(tagName, null, null));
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

        Field[] declaredFields = entityClass.getDeclaredFields();
        for(Field item : declaredFields) {
            if(!item.isAccessible()) {
                item.setAccessible(true);
            }

            IotField field = item.getAnnotation(IotField.class);
            if(field != null) {
                fields.add(new IotFieldMeta(field, item));
            }
        }

        this.paramSql = "("+this.fields.stream().map(item -> "?").collect(Collectors.joining(","))+")";
        this.insertSql = "(" + this.fields.stream().map(item -> item.getName()).collect(Collectors.joining(","))+")";

        if(this.sTable.using()) {
            if(!CollectionUtils.isEmpty(this.tags)) {
                if (StringUtils.hasText(sTable.value())) {
                    this.tagInsertSql = "USING " + sTable.value() + " (" + tags.stream().map(item -> item.getName()).collect(Collectors.joining(",")) + ")";
                    this.tagParamSql = "(" + this.tags.stream().map(item -> "?").collect(Collectors.joining(",")) + ")";
                } else {
                    throw new TaosException("["+entityClass.getSimpleName()+"]自动创建数据表必须指定超级表表名[STable#value()]");
                }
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
        return this.sTable.value();
    }

    public String getTableName(Object entity) {
        return null;
    }

    public List<SqlParameterValue> getParams(Object entity) {
        List<SqlParameterValue> parameterValue = new ArrayList<>();

        // 再解析fields
        for (int i=0; i<this.fields.size(); i++) {
            SqlParameterValue value = getValue(entity, this.fields.get(i).getField());
            parameterValue.add(value);
        }

        return parameterValue;
    }

    @Override
    public String getStatement(Object entity) {
        return null;
    }

    @Override
    public String getStatement(List batch) {
        return null;
    }

    public List<SqlParameterValue> getTagParams(String tableName) {
        List<SqlParameterValue> params = new ArrayList<>();
        if(!CollectionUtils.isEmpty(this.tags)) {
            this.tags.forEach(item -> {
                TagValue tagValue = this.tagsResolver.resolve(tableName, item.getName());
                if(tagValue != null) {
                    params.add(new SqlParameterValue(tagValue.getType(), tagValue.getValue()));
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

    public List<IotTagMeta> getTags() {
        return tags;
    }

    public List<IotFieldMeta> getFields() {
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
}
