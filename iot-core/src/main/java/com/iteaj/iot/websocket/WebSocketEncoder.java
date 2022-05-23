package com.iteaj.iot.websocket;

import com.iteaj.iot.FrameworkComponent;
import com.iteaj.iot.Protocol;
import com.iteaj.iot.ProtocolPreservable;
import com.iteaj.iot.SocketMessage;
import com.iteaj.iot.protocol.socket.AbstractSocketProtocol;
import com.iteaj.iot.server.ServerMessage;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;
import io.netty.handler.codec.http.websocketx.BinaryWebSocketFrame;
import io.netty.handler.codec.http.websocketx.CloseWebSocketFrame;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.util.ReferenceCounted;

import java.util.List;

@ChannelHandler.Sharable
public class WebSocketEncoder extends MessageToMessageEncoder<Object> {

    private FrameworkComponent component;

    public WebSocketEncoder(FrameworkComponent component) {
        this.component = component;
    }

    @Override
    protected void encode(ChannelHandlerContext ctx, Object msg, List<Object> out) throws Exception {
        SocketMessage writeMessage;
        if(msg instanceof AbstractSocketProtocol) {
            writeMessage = ((AbstractSocketProtocol) msg).responseMessage();
            if(msg instanceof ProtocolPreservable) {
                if(((ProtocolPreservable) msg).isRelation()) {
                    component.protocolFactory().add((String) ((ProtocolPreservable) msg)
                            .relationKey(), (Protocol) msg, ((ProtocolPreservable) msg).getTimeout());
                }
            }
        } else if(msg instanceof WebSocketMessage) {
            writeMessage = (ServerMessage) msg;
        } else {
            // 处理编码器会自动释放一次
            if(msg instanceof ReferenceCounted) {
                ((ReferenceCounted) msg).retain();
            }
            out.add(msg);
            return;
        }

        if(writeMessage instanceof WebSocketMessage) {
            if(writeMessage.getMessage() == null) {
                writeMessage.writeBuild();
            }

            WebSocketFrameType type = ((WebSocketMessage) writeMessage).frameType();
            if(type == WebSocketFrameType.Text) {
                out.add(new TextWebSocketFrame(Unpooled.copiedBuffer(writeMessage.getMessage())));
            } else if(type == WebSocketFrameType.Binary) {
                out.add(new BinaryWebSocketFrame(Unpooled.copiedBuffer(writeMessage.getMessage())));
            } else if(type == WebSocketFrameType.Close) {
                out.add(createCloseWebSocketFrame(writeMessage));
            } else {
                ctx.fireExceptionCaught(new WebSocketException("不支持的Websocket帧类型["+type+"]"));
            }
        } else {
            ctx.fireExceptionCaught(new WebSocketException("Websocket只支持编码报文类型["+WebSocketMessage.class.getSimpleName()+"]"));
        }
    }

    private CloseWebSocketFrame createCloseWebSocketFrame(SocketMessage requestMessage) {
        WebSocketCloseBody closeBody = (WebSocketCloseBody) requestMessage.getBody();
        return new CloseWebSocketFrame(closeBody.getStatus(), closeBody.getReasonText());
    }
}
