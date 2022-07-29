package com.iteaj.iot.tools.db.rdbms;

import com.iteaj.iot.tools.db.DBManager;
import com.iteaj.iot.tools.db.DBMeta;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RdbmsManager implements DBManager<RdbmsHandle> {

    private JdbcTemplate rdbmsTemplate;
    private Map<String, DBMeta> tableNameAndMetaMap = new ConcurrentHashMap<>();

    public RdbmsManager(JdbcTemplate rdbmsTemplate) {
        this.rdbmsTemplate = rdbmsTemplate;
    }

    @Override
    public DBMeta getDBMeta(String tableName) {
        return tableNameAndMetaMap.get(tableName);
    }

    @Override
    public DBMeta remove(String tableName) {
        return tableNameAndMetaMap.get(tableName);
    }

    @Override
    public DBMeta register(String tableName, DBMeta meta) {
        return tableNameAndMetaMap.put(tableName, meta);
    }

    @Override
    public DBMeta registerIfAbsent(String tableName, DBMeta meta) {
        if(!tableNameAndMetaMap.containsKey(tableName)) {
            tableNameAndMetaMap.put(tableName, meta);
        }
        return null;
    }

    @Override
    public int insert(String tableName, Object entity) {
        return 0;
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

    }
}
