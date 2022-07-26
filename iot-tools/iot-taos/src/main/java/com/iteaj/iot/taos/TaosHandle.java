package com.iteaj.iot.taos;

import com.iteaj.iot.Protocol;
import com.iteaj.iot.handle.proxy.ProtocolHandleProxy;

public interface TaosHandle<T extends Protocol> extends ProtocolHandleProxy<T>, IotTaos {

    /**
     * @see TaosEntity
     * @param protocol
     * @return 返回的对象必须是 {@link TaosEntity}的子类
     */
    @Override
    Object handle(T protocol);

}
