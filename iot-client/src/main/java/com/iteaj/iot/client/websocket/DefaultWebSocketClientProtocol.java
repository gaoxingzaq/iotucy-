package com.iteaj.iot.client.websocket;

import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.client.protocol.ServerInitiativeProtocol;
import com.iteaj.iot.message.DefaultMessageHead;
import com.iteaj.iot.websocket.WebSocketFrameType;
import com.iteaj.iot.websocket.WebSocketMessageBody;
import com.iteaj.iot.websocket.WebSocketProtocolType;

public class DefaultWebSocketClientProtocol extends ServerInitiativeProtocol<DefaultWebSocketClientMessage> {

    private DefaultWebSocketClientMessage response;

    public DefaultWebSocketClientProtocol(DefaultWebSocketClientMessage requestMessage) {
        super(requestMessage);
    }

    @Override
    protected void doBuildRequestMessage(DefaultWebSocketClientMessage requestMessage) {

    }

    public void response(DefaultWebSocketClientMessage response) {
        this.response = response;
    }

    public void response(String text) {
        String channelId = requestMessage().getChannelId();
        DefaultMessageHead messageHead = new DefaultMessageHead(channelId, null, WebSocketProtocolType.Default_Client);
        this.response = new DefaultWebSocketClientMessage(messageHead, new WebSocketMessageBody(text)).setFrameType(WebSocketFrameType.Text);
    }

    public void response(byte[] binaryData) {
        String channelId = requestMessage().getChannelId();
        DefaultMessageHead messageHead = new DefaultMessageHead(channelId, null, WebSocketProtocolType.Default_Client);
        this.response = new DefaultWebSocketClientMessage(messageHead, new WebSocketMessageBody(binaryData)).setFrameType(WebSocketFrameType.Binary);
    }

    @Override
    protected DefaultWebSocketClientMessage doBuildResponseMessage() {
        return this.response;
    }

    @Override
    public ProtocolType protocolType() {
        return WebSocketProtocolType.Default_Server;
    }
}
