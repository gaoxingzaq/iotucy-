package com.iteaj.iot.client.websocket;

import com.iteaj.iot.client.ClientMessage;
import com.iteaj.iot.websocket.WebSocketMessage;

public abstract class WebSocketClientMessage extends ClientMessage implements WebSocketMessage {

    public WebSocketClientMessage(byte[] message) {
        super(message);
    }

    public WebSocketClientMessage(MessageHead head) {
        super(head);
    }

    public WebSocketClientMessage(MessageHead head, MessageBody body) {
        super(head, body);
    }
}
