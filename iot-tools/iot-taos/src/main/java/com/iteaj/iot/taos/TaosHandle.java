package com.iteaj.iot.taos;

import com.iteaj.iot.Protocol;
import com.iteaj.iot.ProtocolHandle;

public interface TaosHandle<T extends Protocol> extends ProtocolHandle<T>, IotTaos {

    String DEFAULT_TEMPLATE = "jdbcTemplate";

    /**
     * @see TaosEntity
     * @param protocol
     * @return 返回的对象必须是 {@link TaosEntity}的子类
     */
    @Override
    Object handle(T protocol);

    /**
     * 使用的jdbc模板, 用来支持多Taos数据源
     * @return jdbcTemplate名称, 通过spring容器获取
     */
    default String jdbcTemplate(Object entity) {
        return DEFAULT_TEMPLATE;
    }
}
