package com.iteaj.iot.tools.db.sql;

import com.iteaj.iot.tools.db.DBMeta;
import org.springframework.jdbc.core.SqlParameterValue;

import java.util.List;

/**
 * 居于sql的数据存储元信息
 */
public interface SqlMeta extends DBMeta {

    @Override
    List<SqlParameterValue> getParams(Object entity);
}
