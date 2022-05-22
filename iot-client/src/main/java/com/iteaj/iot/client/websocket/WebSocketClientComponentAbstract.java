package com.iteaj.iot.client.websocket;

import io.netty.handler.codec.http.websocketx.WebSocketClientHandshaker;
import io.netty.handler.codec.http.websocketx.WebSocketClientHandshakerFactory;

public abstract class WebSocketClientComponentAbstract<M extends WebSocketClientMessage> implements WebSocketClientComponent<M>{

    @Override
    public WebSocketClientHandshaker createClientHandShaker() {
        WebSocketClientHandshaker handshaker = WebSocketClientHandshakerFactory
                .newHandshaker(null, null, null, false, null);
        return handshaker;
    }
}
