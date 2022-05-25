package com.iteaj.iot.client.mqtt.impl;

import com.iteaj.iot.client.mqtt.MqttConnectProperties;
import io.netty.handler.codec.mqtt.MqttTopicSubscription;

/**
 * mqtt订阅监听器
 * @see DefaultMqttComponent Spring容器里面包含监听器对象则默认启用此组件
 */
public interface MqttSubscribeListener {

    /**
     * 要订阅的topic
     * @return
     */
    MqttTopicSubscription topic();

    /**
     * 要订阅的服务器配置
     * @see org.springframework.lang.Nullable
     * @see DefaultMqttConnectProperties 默认的mqtt broker配置
     * @see DefaultMqttComponent#DefaultMqttComponent(MqttConnectProperties)  如果没有指定将使用默认客户端
     * @return
     */
    MqttConnectProperties properties();

    /**
     * 订阅监听
     */
    void onSubscribe(DefaultMqttSubscribeProtocol protocol);
}
