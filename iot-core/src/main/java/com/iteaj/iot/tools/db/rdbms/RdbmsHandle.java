package com.iteaj.iot.tools.db.rdbms;

import com.iteaj.iot.Protocol;
import com.iteaj.iot.handle.proxy.ProtocolHandleProxy;
import com.iteaj.iot.tools.db.IotJdbc;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 关系型数据库数据采集代理
 * @param <T>
 */
public interface RdbmsHandle<T extends Protocol> extends ProtocolHandleProxy<T> {

    DefaultRdbmsDatabaseSource databaseSource = new DefaultRdbmsDatabaseSource();

    /**
     * 要写入的表的表名
     * @return
     */
    String tableName();

    default JdbcTemplate rdbmsJdbcTemplate(Object entity) {
        return databaseSource.rdbmsJdbcTemplate;
    }

    /**
     * 默认的Rdbms数据源
     */
    class DefaultRdbmsDatabaseSource {
        public JdbcTemplate rdbmsJdbcTemplate;
    }
}
