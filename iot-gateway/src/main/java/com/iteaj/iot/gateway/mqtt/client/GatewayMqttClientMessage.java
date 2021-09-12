package com.iteaj.iot.gateway.mqtt.client;

import com.iteaj.iot.client.mqtt.message.MqttClientMessage;
import io.netty.handler.codec.mqtt.MqttPublishMessage;
import io.netty.handler.codec.mqtt.MqttQoS;

/**
 * create time: 2021/9/12
 *
 * @author iteaj
 * @since 1.0
 */
public class GatewayMqttClientMessage extends MqttClientMessage {

    public GatewayMqttClientMessage(MqttPublishMessage message) {
        super(message);
    }

    public GatewayMqttClientMessage(MessageHead head, String topic) {
        super(head, topic);
    }

    public GatewayMqttClientMessage(MessageHead head, MqttQoS qos, String topic) {
        super(head, qos, topic);
    }

    public GatewayMqttClientMessage(MessageHead head, MessageBody body, String topic) {
        super(head, body, topic);
    }

    public GatewayMqttClientMessage(MessageHead head, MessageBody body, MqttQoS qos, String topic) {
        super(head, body, qos, topic);
    }

    @Override
    protected MessageHead doBuild(byte[] payload) {
        return null;
    }
}
