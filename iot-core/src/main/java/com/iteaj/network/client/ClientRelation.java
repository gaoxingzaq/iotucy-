package com.iteaj.network.client;

import com.iteaj.network.Protocol;
import com.iteaj.network.server.AbstractServerProtocol;

/**
 * 用来处理应用程序客户端和服务端之间的关联关系
 * 应用客户端发起 -> 请求设备服务端 -> 请求设备 -> 设备响应 -> 响应客户端
 */
@Deprecated
public interface ClientRelation<T extends ClientRelation> extends AppClientSync<T> {

    /**
     * 同步执行
     * @param timeout
     * @return
     */
    T sync(long timeout);

    @Override
    T timeout(long timeout);

    /**
     * 用来声明此次请求是否需要加入超时管理器
     * @see com.iteaj.network.AbstractProtocolTimeoutManager
     * @return
     */
    default boolean isRelation() {
        return getTimeout() > 0;
    }

    ClientRelationEntity getClientEntity();

    void setClientEntity(ClientRelationEntity entity);

    @Override
    default AbstractServerProtocol appInitiativeProtocol() {
        throw new UnsupportedOperationException();
    }

    @Override
    default AppClientSync setAppInitiativeProtocol(AbstractServerProtocol protocol) {
        throw new UnsupportedOperationException();
    }
}
