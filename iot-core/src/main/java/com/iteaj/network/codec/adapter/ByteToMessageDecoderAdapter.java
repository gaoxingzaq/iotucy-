package com.iteaj.network.codec.adapter;

import com.iteaj.network.AbstractMessage;
import com.iteaj.network.codec.IotMessageDecoder;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;

import java.util.List;

public abstract class ByteToMessageDecoderAdapter extends ByteToMessageDecoder implements IotMessageDecoder {

    private Class<? extends AbstractMessage> messageClass;

    public ByteToMessageDecoderAdapter(Class<? extends AbstractMessage> messageClass) {
        this.messageClass = messageClass;
    }

    @Override
    protected final void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        out.add(proxy(ctx, in));
    }

    @Override
    public abstract AbstractMessage doDecode(ChannelHandlerContext ctx, ByteBuf in);

    @Override
    public Class<? extends AbstractMessage> getMessageClass() {
        return this.messageClass;
    }

    @Override
    public IotMessageDecoder setMessageClass(Class<? extends AbstractMessage> messageClass) {
        this.messageClass = messageClass;
        return this;
    }
}
