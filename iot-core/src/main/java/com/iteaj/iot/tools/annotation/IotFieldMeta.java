package com.iteaj.iot.tools.annotation;

import com.iteaj.iot.tools.db.DefaultFieldMeta;
import com.iteaj.iot.tools.db.FieldMeta;
import com.iteaj.iot.tools.db.TableFieldMapper;
import org.springframework.util.StringUtils;

import java.lang.reflect.Field;
import java.sql.Types;

/**
 * @see IotField
 * @see IotTable
 */
public class IotFieldMeta extends DefaultFieldMeta implements FieldMeta {

    private Field field;

    private IotField iotField;

    public IotFieldMeta(IotField iotField, Field field) {
        super(Types.NULL, null);
        this.field = field;
        this.iotField = iotField;
        // 通过java属性类型获取表字段类型
        if(iotField.type() == Types.NULL) {
            this.setType(TableFieldMapper.javaTypeToFieldType(field.getType()));
        } else {
            this.setType(iotField.type());
        }

        // 处理字段名
        if(StringUtils.hasText(iotField.value())) {
            this.setName(iotField.value());
        } else {
            this.setName(field.getName());
        }
    }

    public Field getField() {
        return field;
    }

    public IotField getIotField() {
        return iotField;
    }

}
