package com.iteaj.iot.tools.db;

import com.iteaj.iot.tools.db.rdbms.RdbmsHandle;
import com.iteaj.iot.tools.db.rdbms.RdbmsSqlManager;
import com.iteaj.iot.tools.db.rdbms.RdbmsProtocolHandleProxyMatcher;
import org.springframework.beans.factory.BeanCreationException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

@ConditionalOnBean(RdbmsHandle.class)
public class RdbmsConfiguration {

    /**
     * 使用默认数据源
     * @param rdbmsDataSource
     * @return
     */
    @Bean
    public JdbcTemplate rdbmsJdbcTemplate(DataSource rdbmsDataSource) {
        return RdbmsHandle.databaseSource.rdbmsJdbcTemplate = new JdbcTemplate(rdbmsDataSource);
    }

    @Bean
    public DataSource rdbmsDataSource(IotJdbcProperties properties) {
        if(properties.getDatasource() == null) {
            throw new BeanCreationException("未配置数据源[iot.jdbc.datasource.xx]");
        }

        return properties.getDatasource().build();
    }

    /**
     * 关系型数据库数据采集管理
     * @return
     */
    @Bean
    public RdbmsSqlManager rdbmsManager(JdbcTemplate rdbmsJdbcTemplate) {
        return new RdbmsSqlManager(rdbmsJdbcTemplate);
    }

    /**
     * 关系型数据库采集代理
     * @param rdbmsSqlManager
     * @return
     */
    @Bean
    public RdbmsProtocolHandleProxyMatcher rdbmsProtocolHandleProxyMatcher(RdbmsSqlManager rdbmsSqlManager) {
        return new RdbmsProtocolHandleProxyMatcher(rdbmsSqlManager);
    }
}
