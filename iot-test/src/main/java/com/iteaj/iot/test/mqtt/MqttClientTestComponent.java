package com.iteaj.iot.test.mqtt;

import com.iteaj.iot.client.mqtt.MqttClientComponent;
import com.iteaj.iot.client.mqtt.MqttConnectProperties;
import com.iteaj.iot.AbstractProtocol;
import io.netty.handler.codec.mqtt.MqttMessageBuilders;
import io.netty.handler.codec.mqtt.MqttQoS;

public class MqttClientTestComponent extends MqttClientComponent<MqttClientTestMessage> {

    public MqttClientTestComponent(MqttConnectProperties config) {
        super(config);
    }

    @Override
    protected void doSubscribe(MqttMessageBuilders.SubscribeBuilder subscribe) {
        subscribe.addSubscription(MqttQoS.AT_LEAST_ONCE, "least");
        subscribe.addSubscription(MqttQoS.EXACTLY_ONCE, "exactly");
    }

    @Override
    public String getName() {
        return "mqtt客户端测试";
    }

    @Override
    public String getDesc() {
        return "用于测试mqtt协议";
    }

    @Override
    public AbstractProtocol getProtocol(MqttClientTestMessage message) {
        return null;
    }
}
