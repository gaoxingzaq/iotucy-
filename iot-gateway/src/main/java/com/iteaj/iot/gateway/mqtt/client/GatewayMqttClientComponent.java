package com.iteaj.iot.gateway.mqtt.client;

import com.iteaj.iot.AbstractProtocol;
import com.iteaj.iot.client.mqtt.MqttClientComponent;
import com.iteaj.iot.client.mqtt.MqttConnectProperties;
import io.netty.handler.codec.mqtt.MqttMessageBuilders;

/**
 * create time: 2021/9/12
 *
 * @author iteaj
 * @since 1.0
 */
public class GatewayMqttClientComponent extends MqttClientComponent<GatewayMqttClientMessage> {

    public GatewayMqttClientComponent(MqttConnectProperties config) {
        super(config);
    }

    @Override
    public String getName() {
        return null;
    }

    @Override
    public String getDesc() {
        return null;
    }

    @Override
    public AbstractProtocol getProtocol(GatewayMqttClientMessage message) {
        return null;
    }

    @Override
    protected void doSubscribe(MqttMessageBuilders.SubscribeBuilder subscribe, MqttConnectProperties client) {

    }
}
