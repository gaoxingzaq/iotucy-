package com.iteaj.network.codec.adapter;

import com.iteaj.network.AbstractMessage;
import com.iteaj.network.ProtocolException;
import com.iteaj.network.codec.IotDecoder;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import org.springframework.beans.BeanUtils;

import java.nio.ByteOrder;

public class LengthFieldBasedFrameDecoderAdapter extends LengthFieldBasedFrameDecoder implements IotDecoder {

    private Class<AbstractMessage> messageClass;

    public LengthFieldBasedFrameDecoderAdapter(int maxFrameLength, int lengthFieldOffset, int lengthFieldLength) {
        super(maxFrameLength, lengthFieldOffset, lengthFieldLength);
    }

    public LengthFieldBasedFrameDecoderAdapter(int maxFrameLength, int lengthFieldOffset, int lengthFieldLength, int lengthAdjustment, int initialBytesToStrip) {
        super(maxFrameLength, lengthFieldOffset, lengthFieldLength, lengthAdjustment, initialBytesToStrip);
    }

    public LengthFieldBasedFrameDecoderAdapter(int maxFrameLength, int lengthFieldOffset, int lengthFieldLength, int lengthAdjustment, int initialBytesToStrip, boolean failFast) {
        super(maxFrameLength, lengthFieldOffset, lengthFieldLength, lengthAdjustment, initialBytesToStrip, failFast);
    }

    public LengthFieldBasedFrameDecoderAdapter(ByteOrder byteOrder, int maxFrameLength, int lengthFieldOffset, int lengthFieldLength, int lengthAdjustment, int initialBytesToStrip, boolean failFast) {
        super(byteOrder, maxFrameLength, lengthFieldOffset, lengthFieldLength, lengthAdjustment, initialBytesToStrip, failFast);
    }

    @Override
    public Class<AbstractMessage> getClazz() {
        return messageClass;
    }

    public void setMessageClass(Class<AbstractMessage> messageClass) {
        this.messageClass = messageClass;
    }

    @Override
    public AbstractMessage decode(ChannelHandlerContext ctx, ByteBuf in) throws Exception {
        Object decode = super.decode(ctx, in);
        if(decode instanceof ByteBuf) {
            int readableBytes = ((ByteBuf) decode).readableBytes();
            byte[] message = new byte[readableBytes];
            ((ByteBuf) decode).readBytes(message);
            return BeanUtils.instantiateClass(getClazz().getConstructor(byte[].class), message).build();
        } else if(decode == null) {
            return null;
        } else {
            throw new ProtocolException("解码错误");
        }
    }
}
