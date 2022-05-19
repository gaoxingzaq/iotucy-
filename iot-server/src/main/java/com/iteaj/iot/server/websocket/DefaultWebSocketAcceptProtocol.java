package com.iteaj.iot.server.websocket;

import com.iteaj.iot.IotServeBootstrap;
import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.server.SocketServerComponent;
import com.iteaj.iot.server.protocol.ClientInitiativeProtocol;
import com.iteaj.iot.websocket.WebSocketProtocolType;
import io.netty.channel.ChannelFuture;
import io.netty.channel.group.ChannelGroupFuture;

import java.util.Optional;

public class DefaultWebSocketAcceptProtocol extends ClientInitiativeProtocol<DefaultWebSocketServerMessage> {

    private DefaultWebSocketServerMessage response;

    public DefaultWebSocketAcceptProtocol(DefaultWebSocketServerMessage requestMessage) {
        super(requestMessage);
    }

    /**
     * 响应报文到请求的设备
     * @param response
     */
    public void response(DefaultWebSocketServerMessage response) {
        this.response = response;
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
        return this.response;
    }

    @Override
    protected void doBuildRequestMessage(DefaultWebSocketServerMessage requestMessage) { }

    @Override
    public ProtocolType protocolType() {
        return WebSocketProtocolType.Default_Server;
    }
}
