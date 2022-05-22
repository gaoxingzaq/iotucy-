package com.iteaj.iot.client.codec;

import com.iteaj.iot.client.websocket.WebSocketClientComponent;
import com.iteaj.iot.codec.SocketMessageDecoder;
import com.iteaj.iot.codec.adapter.SocketMessageDecoderDelegation;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.FullHttpResponse;
import io.netty.handler.codec.http.HttpResponse;
import io.netty.handler.codec.http.HttpResponseStatus;
import io.netty.handler.codec.http.websocketx.WebSocketClientHandshaker;
import io.netty.handler.codec.http.websocketx.WebSocketFrame;

public class WebSocketClientDecoder extends SimpleChannelInboundHandler<Object> implements SocketMessageDecoderDelegation<ByteBuf> {

    private SocketMessageDecoder delegation;
    private WebSocketClientHandshaker handshaker;

    @Override
    public SocketMessageDecoder<ByteBuf> getDelegation() {
        return this.delegation;
    }

    @Override
    public WebSocketClientDecoder setDelegation(SocketMessageDecoder<ByteBuf> delegation) {
        this.delegation = delegation;
        return this;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, Object msg) throws Exception {
        if(msg instanceof HttpResponse) {
            HttpResponseStatus status = ((HttpResponse) msg).status();
            if(status == HttpResponseStatus.OK) {
                this.handshaker.processHandshake(ctx.channel(), (HttpResponse) msg);
            }
        } else if(msg instanceof WebSocketFrame) {

        } else {
            ctx.fireChannelRead(msg);
        }
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        if(delegation instanceof WebSocketClientComponent) {
            this.handshaker = ((WebSocketClientComponent<?>) delegation).createClientHandShaker();
            this.handshaker.handshake(ctx.channel());
        }

        super.channelActive(ctx);
    }
}
