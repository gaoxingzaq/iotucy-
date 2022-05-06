package com.iteaj.iot.codec.adapter;

import com.iteaj.iot.SocketMessage;
import com.iteaj.iot.codec.SocketMessageDecoder;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.socket.DatagramPacket;
import io.netty.util.ReferenceCounted;

import java.util.List;

/**
 * 用来将{@link SocketMessageDecoder}解码操作委托给对应的组件{@link com.iteaj.iot.FrameworkComponent}
 * @see {@code SocketClientComponent} {@code SocketServerComponent}
 * @param <R>
 */
public interface SocketMessageDecoderDelegation<R extends ReferenceCounted> extends SocketMessageDecoder<R> {

    SocketMessageDecoder<R> getDelegation();

    SocketMessageDecoderDelegation setDelegation(SocketMessageDecoder<R> delegation);

    @Override
    default SocketMessage proxy(ChannelHandlerContext ctx, R in) throws Exception {
        return this.getDelegation().proxy(ctx, in);
    }

    @Override
    default List<? extends SocketMessage> decodes(ChannelHandlerContext ctx, R in) throws Exception {
        return this.getDelegation().decodes(ctx, in);
    }

    @Override
    default SocketMessage doUdpDecode(ChannelHandlerContext ctx, DatagramPacket in) {
        return this.getDelegation().doUdpDecode(ctx, in);
    }

    @Override
    default SocketMessage doTcpDecode(ChannelHandlerContext ctx, ByteBuf in) {
        return this.getDelegation().doTcpDecode(ctx, in);
    }

    @Override
    default Class<? extends SocketMessage> getMessageClass() {
        return this.getDelegation().getMessageClass();
    }

    @Override
    default SocketMessage createMessage(byte[] message) {
        return this.getDelegation().createMessage(message);
    }
}
