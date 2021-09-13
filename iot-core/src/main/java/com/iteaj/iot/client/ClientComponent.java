package com.iteaj.iot.client;

import com.iteaj.iot.*;
import com.iteaj.iot.config.ConnectProperties;
import org.springframework.core.GenericTypeResolver;

public interface ClientComponent<M extends ClientMessage> extends FrameworkComponent, MultiClientManager {

    /**
     * 获取默认客户端配置
     * @return
     */
    ConnectProperties getConfig();

    /**
     * 获取默认客户端
     * @return
     */
    IotClient getClient();

    /**
     * 连接服务器
     */
    void connect();

    /**
     * 获取指定的客户端
     * @param clientKey 客户端标识
     * @return
     */
    IotClient getClient(Object clientKey);

    /**
     * 移除指定的客户端
     * @param clientKey
     */
    IotClient removeClient(Object clientKey);

    /**
     * 创建一个新客户端
     * @param config
     * @return
     */
    IotClient createNewClient(ConnectProperties config);

    /**
     * 断线重连时间(秒)
     * 如果值<=0, 则不进行重连
     */
    default long getReconnectTime() {
        return 30;
    }

    @Override
    default Class<M> getMessageClass() {
        return (Class<M>) GenericTypeResolver.resolveTypeArgument(getClass(), ClientComponent.class);
    }

    @Override
    default ClientComponent getClientComponent() {
        return this;
    }
}
