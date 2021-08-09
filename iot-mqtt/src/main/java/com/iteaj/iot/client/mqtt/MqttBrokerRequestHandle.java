package com.iteaj.iot.client.mqtt;

import com.iteaj.iot.client.ServerRequestClientHandle;

/**
 * Matt broker 推送的业务处理
 * @param <T>
 */
public abstract class MqttBrokerRequestHandle<T extends MqttBrokerRequestProtocol> implements ServerRequestClientHandle<T> {

}
