package com.iteaj.network.test.mqtt;

import com.iteaj.iot.client.mqtt.message.MqttClientMessageAbstract;
import io.netty.handler.codec.mqtt.MqttPublishMessage;

public class MqttClientTestMessage extends MqttClientMessageAbstract {

    public MqttClientTestMessage(MqttPublishMessage message) {
        super(message);
    }

    public MqttClientTestMessage(MessageHead head, String topic) {
        super(head, topic);
    }

    public MqttClientTestMessage(MessageHead head, MessageBody body, String topic) {
        super(head, body, topic);
    }

    @Override
    protected MessageHead doBuild(byte[] payload) {
        return null;
    }

}
