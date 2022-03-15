package com.iteaj.iot.test.taos;

import com.iteaj.iot.taos.TagValue;
import com.iteaj.iot.taos.TagsResolver;
import org.springframework.stereotype.Component;

import java.sql.Types;

@Component
public class TaosTagResolver implements TagsResolver {

    @Override
    public TagValue resolve(String tableName, String tagName) {
        return new TagValue("XiaMen", Types.NCHAR);
    }
}
