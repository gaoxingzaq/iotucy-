package com.iteaj.iot.client.mqtt.impl;

import com.iteaj.iot.AbstractProtocol;
import com.iteaj.iot.ProtocolFactory;
import com.iteaj.iot.client.mqtt.MqttConnectProperties;
import com.iteaj.iot.client.mqtt.message.MqttMessageHead;
import io.netty.handler.codec.mqtt.MqttPublishMessage;
import io.netty.handler.codec.mqtt.MqttTopicSubscription;

import java.util.List;

/**
 * Mqtt客户端默认实现需要的钩子对象
 * @see DefaultMqttMessage
 * @see DefaultMqttComponent#DefaultMqttComponent(MqttDefaultImplProcessor)
 */
public interface MqttDefaultImplProcessor {

    /**
     * 此客户端要订阅的主题
     * @see DefaultMqttComponent#doSubscribe(MqttConnectProperties)
     * @param client
     * @return 当前客户端需要订阅的Topic
     */
    List<MqttTopicSubscription> subscribe(MqttConnectProperties client);

    /**
     * 解析报文头
     * @see DefaultMqttMessage#doBuild(byte[])
     * @param payload
     * @param message
     * @return {@link MqttMessageHead#getEquipCode()} {@link MqttMessageHead#getMessageId()} {@link MqttMessageHead#getType()}
     */
    MqttMessageHead buildHeader(byte[] payload, DefaultMqttMessage message);

    /**
     * 获取指定的协议
     * @see DefaultMqttComponent#getProtocol(DefaultMqttMessage)
     * @param message
     * @param factory
     * @return
     */
    AbstractProtocol getProtocol(DefaultMqttMessage message, ProtocolFactory factory);

    /**
     * 创建默认Mqtt报文
     * @see com.iteaj.iot.client.mqtt.MqttClient#buildPublishMessage(MqttPublishMessage)
     * @param message
     * @return
     */
    default DefaultMqttMessage newInstance(MqttPublishMessage message) {
        return new DefaultMqttMessage(message, this);
    }
}
