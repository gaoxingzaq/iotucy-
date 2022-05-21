package com.iteaj.iot.server.websocket;

import com.iteaj.iot.server.ServerSocketProtocol;
import com.iteaj.iot.websocket.WebSocketServerMessage;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;

import java.util.List;

@ChannelHandler.Sharable
public class WebSocketEncoder extends MessageToMessageEncoder<Object> {

    private static final WebSocketEncoder instance = new WebSocketEncoder();

    protected WebSocketEncoder() { }

    public static WebSocketEncoder getInstance() {
        return instance;
    }

    @Override
    protected void encode(ChannelHandlerContext ctx, Object msg, List<Object> out) throws Exception {
        if(msg instanceof ServerSocketProtocol) {

        } else if(msg instanceof WebSocketServerMessage) {

        } else {
            out.add(msg);
        }
    }
}
