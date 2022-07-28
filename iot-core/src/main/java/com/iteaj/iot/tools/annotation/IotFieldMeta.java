package com.iteaj.iot.tools.annotation;

import com.iteaj.iot.tools.db.FieldMeta;
import com.iteaj.iot.tools.db.TableFieldMapper;
import org.springframework.util.StringUtils;

import java.lang.reflect.Field;
import java.sql.Types;

public class IotFieldMeta implements FieldMeta {

    private Field field;

    private String name;

    private int type;

    private IotField iotField;

    public IotFieldMeta(IotField iotField, Field field) {
        this.field = field;
        this.iotField = iotField;
        // 通过java属性类型获取表字段类型
        if(iotField.type() == Types.NULL) {
            this.type = TableFieldMapper.javaTypeToFieldType(field.getType());
        } else {
            this.type = iotField.type();
        }

        // 处理字段名
        if(StringUtils.hasText(iotField.value())) {
            this.name = iotField.value();
        } else {
            this.name = field.getName();
        }
    }

    public Field getField() {
        return field;
    }

    public IotField getIotField() {
        return iotField;
    }

    public String getName() {
        return name;
    }

    @Override
    public int getType() {
        return 0;
    }
}
