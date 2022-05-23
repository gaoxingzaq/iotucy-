package com.iteaj.iot.client.websocket;

import com.iteaj.iot.Message;
import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.client.protocol.ServerInitiativeProtocol;
import com.iteaj.iot.message.DefaultMessageHead;
import com.iteaj.iot.utils.ByteUtil;
import com.iteaj.iot.websocket.*;
import io.netty.handler.codec.http.websocketx.WebSocketCloseStatus;

import java.nio.charset.Charset;

public class DefaultWebSocketClientProtocol extends ServerInitiativeProtocol<DefaultWebSocketClientMessage> {

    private DefaultWebSocketClientMessage response;

    public DefaultWebSocketClientProtocol(DefaultWebSocketClientMessage requestMessage) {
        super(requestMessage);
    }

    @Override
    protected void doBuildRequestMessage(DefaultWebSocketClientMessage requestMessage) {
        if(requestMessage.frameType() == WebSocketFrameType.Close) {
            byte[] message = requestMessage.getMessage();
            short statusCode = ByteUtil.bytesToShortOfReverse(message, 0);
            byte[] reason = ByteUtil.subBytes(message, 2);
            requestMessage.setBody(new WebSocketCloseBody(WebSocketCloseStatus
                    .valueOf(statusCode), new String(reason, Charset.defaultCharset())));
        }
    }

    /**
     * 响应报文到服务端
     * @param response
     */
    public void response(DefaultWebSocketClientMessage response) {
        this.response = response;
    }

    /**
     * 响应报文到服务端
     * @param text
     */
    public void response(String text) {
        String channelId = requestMessage().getChannelId();
        DefaultMessageHead messageHead = new DefaultMessageHead(channelId, null, WebSocketProtocolType.Default_Client);
        this.response = new DefaultWebSocketClientMessage(messageHead, new WebSocketMessageBody(text)).setFrameType(WebSocketFrameType.Text);
    }

    /**
     * 响应报文到服务端
     * @param binaryData
     */
    public void response(byte[] binaryData) {
        String channelId = requestMessage().getChannelId();
        DefaultMessageHead messageHead = new DefaultMessageHead(channelId, null, WebSocketProtocolType.Default_Client);
        this.response = new DefaultWebSocketClientMessage(messageHead, new WebSocketMessageBody(binaryData)).setFrameType(WebSocketFrameType.Binary);
    }

    /**
     * 关闭此客户端
     * @param status
     * @param reasonText
     */
    public void response(WebSocketCloseStatus status, String reasonText) {
        Message.MessageHead head = requestMessage().getHead();
        WebSocketCloseHead closeHead = new WebSocketCloseHead(head.getEquipCode());
        this.response = new DefaultWebSocketClientMessage(closeHead, new WebSocketCloseBody(status, reasonText)).setFrameType(WebSocketFrameType.Close);
    }

    @Override
    protected DefaultWebSocketClientMessage doBuildResponseMessage() {
        DefaultWebSocketClientMessage requestMessage = this.requestMessage();

        // 关闭报文
        if(requestMessage.frameType() == WebSocketFrameType.Close) {
            Message.MessageHead head = requestMessage.getHead();
            WebSocketCloseHead closeHead = new WebSocketCloseHead(head.getEquipCode());
            return new DefaultWebSocketClientMessage(closeHead
                    , new WebSocketCloseBody()).setFrameType(WebSocketFrameType.Close);
        }
        return this.response;
    }

    @Override
    public ProtocolType protocolType() {
        return WebSocketProtocolType.Default_Server;
    }
}
