package com.iteaj.iot.client.mqtt.gateway;

import com.iteaj.iot.Protocol;
import com.iteaj.iot.ProtocolHandle;
import com.iteaj.iot.handle.proxy.ProtocolHandleProxy;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * <h>mqtt处理器</h>
 * 用于将其他客户端采集的数据发布到mqtt服务器
 * @param <T>
 */
public interface MqttGatewayHandle<T extends Protocol, E> extends ProtocolHandleProxy<T> {

    /**
     * 自定义报文头
     * @return
     */
    default MqttGatewayHead getMqttGatewayHead(E entity) {
        return new MqttGatewayHead(getEquipCode(entity));
    }

    default String getEquipCode(E entity) {
        return getClass().getName();
    }

    /**
     * 是否需要异步执行
     * @return 不为空将异步发送
     */
    default Executor executor() {
        return null;
    }

    /**
     * mqtt服务器配置
     * @param entity {@link #handle(Protocol)}的返回值
     * @return 返回的连接信息即要发布的mqtt服务器配置信息 根据{@link MqttGatewayConnectProperties#getClientId()}标识不同的连接
     */
    MqttGatewayConnectProperties getProperties(E entity);
}
