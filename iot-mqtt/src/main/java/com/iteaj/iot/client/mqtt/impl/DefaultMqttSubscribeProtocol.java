package com.iteaj.iot.client.mqtt.impl;

import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.client.protocol.ServerInitiativeProtocol;

public class DefaultMqttSubscribeProtocol extends ServerInitiativeProtocol<DefaultMqttMessage> {

    public DefaultMqttSubscribeProtocol(DefaultMqttMessage requestMessage) {
        super(requestMessage);
    }

    @Override
    protected void doBuildRequestMessage(DefaultMqttMessage requestMessage) {

    }

    @Override
    protected DefaultMqttMessage doBuildResponseMessage() {
        return null;
    }

    @Override
    public ProtocolType protocolType() {
        return DefaultMqttProtocolType.Subscribe;
    }
}
