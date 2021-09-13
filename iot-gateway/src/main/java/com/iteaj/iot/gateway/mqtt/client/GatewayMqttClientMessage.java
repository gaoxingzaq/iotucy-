package com.iteaj.iot.gateway.mqtt.client;

import com.iteaj.iot.client.mqtt.message.MqttClientMessage;
import com.iteaj.iot.gateway.message.GatewayMessageBody;
import com.iteaj.iot.gateway.message.GatewayMessageHead;
import io.netty.handler.codec.mqtt.MqttPublishMessage;
import io.netty.handler.codec.mqtt.MqttQoS;

/**
 * create time: 2021/9/12
 *  此报文用于处理 代理目标服务器是mqtt broker
 * @author iteaj
 * @since 1.0
 */
public class GatewayMqttClientMessage extends MqttClientMessage {

    public GatewayMqttClientMessage(MqttPublishMessage message) {
        super(message);
    }

    public GatewayMqttClientMessage(GatewayMessageHead head, String topic) {
        super(head, topic);
    }

    public GatewayMqttClientMessage(GatewayMessageHead head, MqttQoS qos, String topic) {
        super(head, qos, topic);
    }

    public GatewayMqttClientMessage(GatewayMessageHead head, GatewayMessageBody body, String topic) {
        super(head, body, topic);
    }

    public GatewayMqttClientMessage(GatewayMessageHead head, GatewayMessageBody body, MqttQoS qos, String topic) {
        super(head, body, qos, topic);
    }

    @Override
    protected MessageHead doBuild(byte[] payload) {
        return null;
    }
}
