package com.iteaj.iot.tools.db;

import com.iteaj.iot.handle.proxy.ProtocolHandleProxy;

import java.util.List;

/**
 * 数据管理
 * @param <P>
 */
public interface DBManager<P extends ProtocolHandleProxy> {

    /**
     * @param tableName
     * @return 返回数据存储元信息
     */
    DBMeta getDBMeta(String tableName);

    /**
     * 移除某个表的元数据对象
     * @param tableName
     * @return
     */
    DBMeta remove(String tableName);

    /**
     * 注册数据存储元对象 如果tableName已经存在则覆盖
     * @param tableName
     * @param meta
     * @return
     */
    DBMeta register(String tableName, DBMeta meta);

    /**
     * 注册数据存储元对象 如果tableName已经存在不覆盖
     * @param tableName
     * @param meta
     * @return
     */
    DBMeta registerIfAbsent(String tableName, DBMeta meta);

    /**
     * 单条数据入库
     * @param entity
     * @param tableName 用于获取 {@link DBMeta}
     * @see #getDBMeta(String)
     * @return
     */
    int insert(String tableName, Object entity);

    /**
     * 批量数据入库
     * @param tableName 用于获取 {@link DBMeta}
     * @param entities
     * @see #getDBMeta(String)
     * @return
     */
    int batchInsert(String tableName, List<Object> entities);

    /**
     * 执行
     * @param entity
     * @param handle
     */
    void execute(Object entity, P handle);
}
