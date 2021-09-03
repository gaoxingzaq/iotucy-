package com.iteaj.iot.client.mqtt;

import io.netty.handler.codec.mqtt.MqttMessage;

public class MessageMapper {

    private long createTime;

    private MqttMessage message;

    public MessageMapper(MqttMessage message) {
        this.message = message;
        this.createTime = System.currentTimeMillis();
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public MqttMessage getMessage() {
        return message;
    }

    public void setMessage(MqttMessage message) {
        this.message = message;
    }
}
