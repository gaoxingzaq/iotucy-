package com.iteaj.iot.client.mqtt.impl;

import com.iteaj.iot.AbstractProtocol;
import com.iteaj.iot.client.ClientConnectProperties;
import com.iteaj.iot.client.MultiClientManager;
import com.iteaj.iot.client.mqtt.MessagePublishListener;
import com.iteaj.iot.client.mqtt.MqttClientComponent;
import com.iteaj.iot.client.mqtt.MqttConnectProperties;
import io.netty.handler.codec.mqtt.MqttTopicSubscription;

import java.util.List;

/**
 * Mqtt客户端默认实现
 * @see MqttSubscribeListener spring容器存在此对象将启用此组件
 */
public class DefaultMqttComponent extends MqttClientComponent<DefaultMqttMessage> {

    private static final String NAME = "MQTT(V3.1+)";
    private static final String DESC = "MQTT默认客户端实现";

    private MqttDefaultImplProcessor matcher;

    public DefaultMqttComponent() { }

    public DefaultMqttComponent(MqttConnectProperties config) {
        super(config);
    }

    public DefaultMqttComponent(MqttDefaultImplProcessor matcher) {
        this.matcher = matcher;
    }

    public DefaultMqttComponent(MqttConnectProperties config, MqttDefaultImplProcessor matcher) {
        super(config);
        this.matcher = matcher;
    }

    public DefaultMqttComponent(MqttConnectProperties config, MultiClientManager clientManager, MqttDefaultImplProcessor matcher) {
        super(config, clientManager);
        this.matcher = matcher;
    }

    public DefaultMqttComponent(ClientConnectProperties config, MultiClientManager clientManager
            , MessagePublishListener publishListener, MqttDefaultImplProcessor matcher) {
        super(config, clientManager, publishListener);
        this.matcher = matcher;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getDesc() {
        return DESC;
    }

    @Override
    public AbstractProtocol getProtocol(DefaultMqttMessage message) {
        return new DefaultMqttSubscribeProtocol(message);
    }

    @Override
    protected List<MqttTopicSubscription> doSubscribe(MqttConnectProperties client) {
        return this.getMatcher().subscribe(client);
    }

    @Override
    public Class<DefaultMqttMessage> getMessageClass() {
        return DefaultMqttMessage.class;
    }

    public MqttDefaultImplProcessor getMatcher() {
        return matcher;
    }
}
