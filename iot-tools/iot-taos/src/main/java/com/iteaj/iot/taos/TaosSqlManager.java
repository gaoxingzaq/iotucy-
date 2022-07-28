package com.iteaj.iot.taos;

import com.iteaj.iot.handle.proxy.ProtocolHandleProxy;
import com.iteaj.iot.tools.db.DBManager;

import java.util.List;

public interface TaosSqlManager<P extends ProtocolHandleProxy> extends DBManager<P> {

    /**
     * 解析实体参数到插入sql语句
     * @param tableName
     * @return 返回insert sql
     */
    TaosSqlMeta getDBMeta(String tableName);

    /**
     * 获取sql上下文
     * @param entityClass
     * @return
     */
    SqlContext getSqlContext(Class entityClass);

    /**
     * 批量数据入库
     * @param entityClazz
     * @param entities
     * @return
     */
    int batchInsert(Class entityClazz, List<Object> entities);

    /**
     * 批量数据入库
     * @param entityClazz
     * @param entities
     * @param size 每次入库条数
     * @return
     */
    int batchInsert(Class entityClazz, List<Object> entities, int size);

    /**
     * 执行
     * @param value
     * @param handle
     */
    void execute(Object value, P handle);
}
