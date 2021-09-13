package com.iteaj.iot.gateway.tcp;

import com.iteaj.iot.IotServeBootstrap;
import com.iteaj.iot.SocketMessage;
import com.iteaj.iot.gateway.GatewayConfig;
import com.iteaj.iot.gateway.server.GatewayComponent;
import com.iteaj.iot.gateway.tcp.client.GatewayToTargetProtocol;
import com.iteaj.iot.server.ServerComponent;
import com.iteaj.iot.server.ServerMessage;
import com.iteaj.iot.server.protocol.ClientInitiativeProtocol;
import io.netty.channel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.SocketAddress;

/**
 * create time: 2021/9/12
 *  基于Tcp实现的网关处理器
 * @author iteaj
 * @since 1.0
 */
@ChannelHandler.Sharable
public class DefaultGatewayHandler extends SimpleChannelInboundHandler<SocketMessage> implements ChannelOutboundHandler {

    public static DefaultGatewayHandler INSTANCE = new DefaultGatewayHandler();
    private Logger logger = LoggerFactory.getLogger(DefaultGatewayHandler.class);

    protected DefaultGatewayHandler() { }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, SocketMessage msg) throws Exception {
        final ServerComponent component = IotServeBootstrap.getServerComponent(msg.getClass());
        final GatewayConfig config = ((GatewayComponent) component).getGatewayConfig();
        if(!config.isHandle()) {
            ctx.fireChannelRead(msg);
        } else {
            ctx.fireChannelRead(msg); // 交由下一个处理器处理
        }
    }

    @Override
    public void bind(ChannelHandlerContext ctx, SocketAddress localAddress, ChannelPromise promise) throws Exception {
        ctx.bind(localAddress, promise);
    }

    @Override
    public void connect(ChannelHandlerContext ctx, SocketAddress remoteAddress, SocketAddress localAddress, ChannelPromise promise) throws Exception {
        ctx.connect(remoteAddress, localAddress, promise);
    }

    @Override
    public void disconnect(ChannelHandlerContext ctx, ChannelPromise promise) throws Exception {
        ctx.disconnect(promise);
    }

    @Override
    public void close(ChannelHandlerContext ctx, ChannelPromise promise) throws Exception {
        ctx.close(promise);
    }

    @Override
    public void deregister(ChannelHandlerContext ctx, ChannelPromise promise) throws Exception {
        ctx.deregister(promise);
    }

    @Override
    public void read(ChannelHandlerContext ctx) throws Exception {
        ctx.read();
    }

    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
        // 将报文发布到代理目标服务器
        if(msg instanceof ClientInitiativeProtocol) {
            final ServerComponent component = IotServeBootstrap.getServerComponent(
                    ((ClientInitiativeProtocol<?>) msg).requestMessage().getClass());
            ServerMessage message = ((ClientInitiativeProtocol<?>) msg).responseMessage();
            if(message != null && message.getMessage() != null) {
                new GatewayToTargetProtocol().request();
            } else {
                logger.error("");
            }
        } else {
            ctx.write(promise);
        }
    }

    @Override
    public void flush(ChannelHandlerContext ctx) throws Exception {
        ctx.flush();
    }
}
