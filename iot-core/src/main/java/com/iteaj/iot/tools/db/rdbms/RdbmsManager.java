package com.iteaj.iot.tools.db.rdbms;

import com.iteaj.iot.tools.db.DBManager;
import com.iteaj.iot.tools.db.DBMeta;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlParameterValue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RdbmsManager implements DBManager<RdbmsHandle> {

    private JdbcTemplate rdbmsTemplate;
    private Map<String, DBMeta> tableNameAndMetaMap = new HashMap<>();
    private Map<Class<?>, DBMeta> entityClassAndMetaMap = new HashMap<>();
    protected Logger logger = LoggerFactory.getLogger(getClass());

    public RdbmsManager(JdbcTemplate rdbmsTemplate) {
        this.rdbmsTemplate = rdbmsTemplate;
    }

    @Override
    public RdbmsMeta getDBMeta(String tableName) {
        return (RdbmsMeta) tableNameAndMetaMap.get(tableName);
    }

    public RdbmsMeta getDBMeta(Class entityClass) {
        DBMeta dbMeta = entityClassAndMetaMap.get(entityClass);
        if(dbMeta == null) {
            synchronized (this) {
                dbMeta = entityClassAndMetaMap.get(entityClass);
                if(dbMeta == null) {
                    dbMeta = new RdbmsMeta(entityClass);
                    this.register(dbMeta.getTableName(), dbMeta);
                }

            }
        }

        return (RdbmsMeta) dbMeta;
    }

    @Override
    public RdbmsMeta remove(String tableName) {
        return (RdbmsMeta) tableNameAndMetaMap.get(tableName);
    }

    @Override
    public RdbmsMeta register(String tableName, DBMeta meta) {
        return (RdbmsMeta) tableNameAndMetaMap.put(tableName, meta);
    }

    @Override
    public RdbmsMeta registerIfAbsent(String tableName, DBMeta meta) {
        if(!tableNameAndMetaMap.containsKey(tableName)) {
            tableNameAndMetaMap.put(tableName, meta);
        }
        return null;
    }

    @Override
    public int insert(String tableName, Object entity) {
        RdbmsMeta dbMeta = this.getDBMeta(tableName);
        List<SqlParameterValue> values = dbMeta.getParams(entity);

        return rdbmsTemplate.update(dbMeta.getStatement(), values.toArray());
    }

    @Override
    public int insert(String tableName, Map<String, Object> value) {
        return 0;
    }

    @Override
    public int insert(Class entityClazz, Object entity) {
        return 0;
    }

    @Override
    public int batchInsert(String tableName, List<Object> entities) {
        return 0;
    }

    @Override
    public int batchInsert(Class entityClazz, List<Object> entities) {
        return 0;
    }

    @Override
    public void execute(Object entity, RdbmsHandle handle) {
        RdbmsMeta dbMeta = this.getDBMeta(entity.getClass());
        List<SqlParameterValue> values = dbMeta.getParams(entity);
        this.execUpdate(handle.rdbmsJdbcTemplate(entity), dbMeta, values);
    }

    protected void execUpdate(JdbcTemplate jdbcTemplate, RdbmsMeta meta, List<SqlParameterValue> values) {
        long start = System.currentTimeMillis();
        try {
            jdbcTemplate.update(meta.getStatement(), values.toArray());
        } finally {
            if(logger.isTraceEnabled()) {
                StringBuilder sb = new StringBuilder();
                for (SqlParameterValue value : values) {
                    sb.append(value.getValue()).append(", ");
                }

                logger.trace("Rdbms适配 数据入库({}ms)\r\n\t    Sql：{} \r\n\t params：{}"
                        , System.currentTimeMillis() - start, meta.getStatement()
                        , sb.substring(0, sb.length() - 2));
            }
        }

    }
}
