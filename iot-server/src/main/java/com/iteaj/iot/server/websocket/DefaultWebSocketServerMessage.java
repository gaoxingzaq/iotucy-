package com.iteaj.iot.server.websocket;

import com.iteaj.iot.message.DefaultMessageHead;
import com.iteaj.iot.websocket.WebSocketProtocolType;

public class DefaultWebSocketServerMessage extends WebSocketServerMessageAbstract {

    public DefaultWebSocketServerMessage(byte[] message) {
        super(message);
    }

    public DefaultWebSocketServerMessage(MessageHead head) {
        super(head);
    }

    public DefaultWebSocketServerMessage(MessageHead head, MessageBody body) {
        super(head, body);
    }

    @Override
    protected MessageHead doBuild(byte[] message) {
        return new DefaultMessageHead(getChannelId(), null, WebSocketProtocolType.Default_Server);
    }
}
