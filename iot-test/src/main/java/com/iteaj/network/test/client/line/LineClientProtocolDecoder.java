package com.iteaj.network.test.client.line;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.LineBasedFrameDecoder;

public class LineClientProtocolDecoder extends LineBasedFrameDecoder {

    public LineClientProtocolDecoder(int maxLength) {
        super(maxLength);
    }

    @Override
    protected Object decode(ChannelHandlerContext ctx, ByteBuf buffer) throws Exception {
        Object decode = super.decode(ctx, buffer);
        if(decode instanceof ByteBuf) {
            int i = ((ByteBuf) decode).readableBytes();
            byte[] message = new byte[i];
            ((ByteBuf) decode).readBytes(message);
            return new LineClientMessage(message).build();
        }

        return decode;
    }
}
