package com.iteaj.iot.server.websocket;

import com.iteaj.iot.server.ServerMessage;
import com.iteaj.iot.server.ServerSocketProtocol;
import com.iteaj.iot.websocket.*;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;
import io.netty.handler.codec.http.websocketx.BinaryWebSocketFrame;
import io.netty.handler.codec.http.websocketx.CloseWebSocketFrame;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;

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
        ServerMessage writeMessage;
        if(msg instanceof ServerSocketProtocol) {
            writeMessage = ((ServerSocketProtocol<?>) msg).responseMessage();
        } else if(msg instanceof WebSocketServerMessage) {
            writeMessage = (ServerMessage) msg;
        } else {
            ctx.writeAndFlush(msg);
            return;
        }

        if(writeMessage instanceof WebSocketServerMessage) {
            if(writeMessage.getMessage() == null) {
                writeMessage.writeBuild();
            }

            WebSocketFrameType type = ((WebSocketServerMessage) writeMessage).frameType();
            if(type == WebSocketFrameType.Text) {
                ctx.writeAndFlush(new TextWebSocketFrame(Unpooled.copiedBuffer(writeMessage.getMessage())));
            } else if(type == WebSocketFrameType.Binary) {
                ctx.writeAndFlush(new BinaryWebSocketFrame(Unpooled.copiedBuffer(writeMessage.getMessage())));
            } else if(type == WebSocketFrameType.Close) {
                ctx.writeAndFlush(createCloseWebSocketFrame(writeMessage));
            } else {
                throw new WebSocketException("不支持的Websocket帧类型["+type+"]");
            }
        } else {
            throw new WebSocketException("Websocket只支持编码报文类型["+WebSocketServerMessage.class.getSimpleName()+"]");
        }
    }

    private CloseWebSocketFrame createCloseWebSocketFrame(ServerMessage requestMessage) {
        WebSocketCloseHead closeHead = (WebSocketCloseHead) requestMessage.getHead();
        WebSocketCloseBody closeBody = (WebSocketCloseBody) requestMessage.getBody();
        return new CloseWebSocketFrame(closeHead.getStatus(), closeBody.getReasonText());
    }
}
