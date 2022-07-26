package com.iteaj.iot.taos;

import com.iteaj.iot.handle.proxy.ProtocolHandleProxy;
import com.iteaj.iot.tools.db.DBManager;

import java.util.List;

public interface TaosSqlManager<P extends ProtocolHandleProxy> extends DBManager<P> {

    /**
     * 解析实体参数到插入sql语句
     * @param entityClass
     * @return 返回insert sql
     */
    TaosSqlMeta getDBMeta(Object entityClass);

    /**
     * 获取sql上下文
     * @param entityClass
     * @return
     */
    SqlContext getSqlContext(Class entityClass);

    /**
     * 新增实体到sql上下文
     * @param entity
     * @return
     */
    SqlContext addEntity(Object entity);

    /**
     * 批量新增实体到sql上下文
     * @param entityClass
     * @param entities 所有的对象必须是 {@code entityClass}的实例
     * @return
     */
    SqlContext addEntity(Class entityClass, List<Object> entities);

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
