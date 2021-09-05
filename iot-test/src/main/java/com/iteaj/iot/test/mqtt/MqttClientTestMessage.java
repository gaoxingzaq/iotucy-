package com.iteaj.iot.test.mqtt;

import com.iteaj.iot.client.mqtt.message.MqttClientMessage;
import io.netty.handler.codec.mqtt.MqttPublishMessage;
import io.netty.handler.codec.mqtt.MqttQoS;

public class MqttClientTestMessage extends MqttClientMessage {

    /**
     * 此构造函数必须存在
     * @param message
     */
    public MqttClientTestMessage(MqttPublishMessage message) {
        super(message);
    }

    public MqttClientTestMessage(MessageHead head, String topic) {
        super(head, topic);
    }

    public MqttClientTestMessage(MessageHead head, MqttQoS qos, String topic) {
        super(head, qos, topic);
    }

    public MqttClientTestMessage(MessageHead head, MessageBody body, String topic) {
        super(head, body, topic);
    }

    @Override
    protected MessageHead doBuild(byte[] payload) {
        return null;
    }

}
