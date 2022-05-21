package com.iteaj.iot.server.websocket;

import com.iteaj.iot.server.ServerProtocolHandle;

public class DefaultWebSocketProtocolHandle implements ServerProtocolHandle<DefaultWebSocketAcceptProtocol> {
    
    @Override
    public Object handle(DefaultWebSocketAcceptProtocol protocol) {
        protocol.response("真实什么");
        return null;
    }
}
