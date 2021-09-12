package com.iteaj.iot.gateway.tcp;

import com.iteaj.iot.SocketMessage;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

/**
 * create time: 2021/9/12
 *  基于Tcp实现的网关处理器
 * @author iteaj
 * @since 1.0
 */
@ChannelHandler.Sharable
public class DefaultGatewayHandler extends SimpleChannelInboundHandler<SocketMessage> {

    public static DefaultGatewayHandler INSTANCE = new DefaultGatewayHandler();

    protected DefaultGatewayHandler() { }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, SocketMessage msg) throws Exception {

    }
}
