package com.iteaj.iot.server.websocket.impl;

import com.iteaj.iot.AbstractProtocol;
import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.config.ConnectProperties;
import com.iteaj.iot.server.protocol.ClientInitiativeProtocol;
import com.iteaj.iot.server.websocket.WebSocketServerComponentAbstract;

/**
 * 默认WebSocket服务端组件
 */
public class DefaultWebSocketServerComponent extends WebSocketServerComponentAbstract<DefaultWebSocketServerMessage> {

    public DefaultWebSocketServerComponent(ConnectProperties connectProperties) {
        super(connectProperties);
    }

    @Override
    public String getDesc() {
        return "websocket服务端默认实现";
    }

    @Override
    public Class<DefaultWebSocketServerMessage> getMessageClass() {
        return DefaultWebSocketServerMessage.class;
    }

    @Override
    public DefaultWebSocketServerMessage createMessage(byte[] message) {
        return new DefaultWebSocketServerMessage(message);
    }

    @Override
    public AbstractProtocol getProtocol(DefaultWebSocketServerMessage message) {
        return new DefaultWebSocketServerProtocol(message);
    }

    @Override
    protected ClientInitiativeProtocol<DefaultWebSocketServerMessage> instanceProtocol(DefaultWebSocketServerMessage message, ProtocolType type) {
        return null;
    }

    @Override
    public String getName() {
        return "websocket(Server)";
    }
}
