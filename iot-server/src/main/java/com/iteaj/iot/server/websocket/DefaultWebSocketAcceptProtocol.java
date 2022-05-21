package com.iteaj.iot.server.websocket;

import com.iteaj.iot.IotServeBootstrap;
import com.iteaj.iot.Message;
import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.message.DefaultMessageBody;
import com.iteaj.iot.message.DefaultMessageHead;
import com.iteaj.iot.server.SocketServerComponent;
import com.iteaj.iot.server.protocol.ClientInitiativeProtocol;
import com.iteaj.iot.websocket.WebSocketCloseBody;
import com.iteaj.iot.websocket.WebSocketCloseHead;
import com.iteaj.iot.websocket.WebSocketFrameType;
import com.iteaj.iot.websocket.WebSocketProtocolType;
import io.netty.channel.ChannelFuture;
import io.netty.channel.group.ChannelGroupFuture;
import io.netty.handler.codec.http.websocketx.WebSocketCloseStatus;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

public class DefaultWebSocketAcceptProtocol extends ClientInitiativeProtocol<DefaultWebSocketServerMessage> {

    private DefaultWebSocketServerMessage response;

    public DefaultWebSocketAcceptProtocol(DefaultWebSocketServerMessage requestMessage) {
        super(requestMessage);
    }

    /**
     * 响应文本数据
     * @param text
     */
    public void response(String text) {
        Message.MessageHead head = this.requestMessage().getHead();
        DefaultMessageHead messageHead = new DefaultMessageHead(head.getEquipCode(), head.getMessageId(), head.getType());
        this.response = new DefaultWebSocketServerMessage(messageHead,
                new DefaultMessageBody(text.getBytes(StandardCharsets.UTF_8)), WebSocketFrameType.Text);
    }

    /**
     * 响应二进制数据
     * @param binaryData
     */
    public void response(byte[] binaryData) {
        Message.MessageHead head = this.requestMessage().getHead();
        DefaultMessageHead messageHead = new DefaultMessageHead(head.getEquipCode(), head.getMessageId(), head.getType());
        this.response = new DefaultWebSocketServerMessage(messageHead,new DefaultMessageBody(binaryData), WebSocketFrameType.Binary);
    }

    /**
     * 响应报文到请求的设备
     * @param response
     */
    public void response(DefaultWebSocketServerMessage response) {
        this.response = response;
    }

    /**
     * 响应客户端的关闭帧
     * @param rsv
     * @param message
     */
    public void response(int rsv, byte[] message) {
        Message.MessageHead head = requestMessage().getHead();
        WebSocketCloseHead closeHead = new WebSocketCloseHead(head.getEquipCode(), head.getType(), rsv);
        this.response = new DefaultWebSocketServerMessage(closeHead, new WebSocketCloseBody(message));
    }

    /**
     * 响应客户端的关闭帧
     * @param status
     * @param reasonText
     */
    public void response(WebSocketCloseStatus status, String reasonText) {
        Message.MessageHead head = requestMessage().getHead();
        WebSocketCloseHead closeHead = new WebSocketCloseHead(head.getEquipCode(), head.getType(), status);
        this.response = new DefaultWebSocketServerMessage(closeHead, new WebSocketCloseBody(reasonText));
    }

    /**
     * 向指定的设备写出报文
     * @param equipCode 设备编号
     * @param msg 报文
     * @return
     */
    public static Optional<ChannelFuture> write(String equipCode, DefaultWebSocketServerMessage msg) {
        SocketServerComponent serverComponent = IotServeBootstrap.getServerComponent(DefaultWebSocketServerMessage.class);
        if(serverComponent instanceof DefaultWebSocketServerComponent) {
            return Optional.of(serverComponent.writeAndFlush(equipCode, msg));
        } else {
            throw new IllegalStateException("未启用websocket组件[DefaultWebSocketServerComponent]");
        }
    }

    /**
     * 发送报文到所有指定uri的通道
     * @param uri
     * @param msg
     * @return
     */
    public static Optional<ChannelGroupFuture> writeGroup(String uri, DefaultWebSocketServerMessage msg) {
        SocketServerComponent serverComponent = IotServeBootstrap.getServerComponent(DefaultWebSocketServerMessage.class);
        if(serverComponent instanceof DefaultWebSocketServerComponent) {
            return ((DefaultWebSocketServerComponent) serverComponent).writeGroup(uri, msg);
        } else {
            throw new IllegalStateException("未启用websocket组件[DefaultWebSocketServerComponent]");
        }
    }

    /**
     * 发送报文到
     * @param uri
     * @param msg
     * @param matcher 匹配要写入到哪些客户端
     * @return
     */
    public static Optional<ChannelGroupFuture> writeGroup(String uri, DefaultWebSocketServerMessage msg, WebSocketChannelMatcher matcher) {
        SocketServerComponent serverComponent = IotServeBootstrap.getServerComponent(DefaultWebSocketServerMessage.class);
        if(serverComponent instanceof DefaultWebSocketServerComponent) {
            return ((DefaultWebSocketServerComponent) serverComponent).writeGroup(uri, msg, matcher);
        } else {
            throw new IllegalStateException("未启用websocket组件[DefaultWebSocketServerComponent]");
        }
    }

    @Override
    protected DefaultWebSocketServerMessage doBuildResponseMessage() {
        DefaultWebSocketServerMessage requestMessage = this.requestMessage();

        // 关闭报文
        if(requestMessage.frameType() == WebSocketFrameType.Close && this.response == null) {
            Message.MessageHead head = requestMessage.getHead();
            WebSocketCloseHead closeHead = new WebSocketCloseHead(head.getEquipCode(), head.getType());
            return new DefaultWebSocketServerMessage(closeHead, new WebSocketCloseBody());
        }

        return this.response;
    }

    @Override
    protected void doBuildRequestMessage(DefaultWebSocketServerMessage requestMessage) { }

    @Override
    public ProtocolType protocolType() {
        return WebSocketProtocolType.Default_Server;
    }
}
