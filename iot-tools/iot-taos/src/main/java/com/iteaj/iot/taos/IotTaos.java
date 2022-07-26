package com.iteaj.iot.taos;

import com.iteaj.iot.tools.db.IotJdbc;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Taos物联网分布式数据库适配
 */
public interface IotTaos extends IotJdbc {

    DefaultTaosDatabaseSource databaseSource = new DefaultTaosDatabaseSource();

    /**
     * 使用的jdbc模板, 用来支持多Taos数据源
     * @return jdbcTemplate
     */
    default JdbcTemplate jdbcTemplate(Object entity) {
        return databaseSource.taosJdbcTemplate;
    }

    /**
     * 默认的taos jdbc数据源
     */
    class DefaultTaosDatabaseSource {
        public JdbcTemplate taosJdbcTemplate;
    }
}
