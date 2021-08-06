package com.iteaj.network.codec.adapter;

import com.iteaj.network.AbstractMessage;
import com.iteaj.network.Message;
import com.iteaj.network.codec.DeviceMessageDecoder;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

/**
 * @see io.netty.channel.ChannelHandler.Sharable 如果是线程安全可以使用
 */
public class SimpleChannelDecoderAdapter extends SimpleChannelInboundHandler<ByteBuf> {

    private DeviceMessageDecoder deviceMessageDecoder;

    public SimpleChannelDecoderAdapter(DeviceMessageDecoder deviceMessageDecoder) {
        this.deviceMessageDecoder = deviceMessageDecoder;
    }

    public SimpleChannelDecoderAdapter(boolean autoRelease, DeviceMessageDecoder deviceMessageDecoder) {
        super(autoRelease);
        this.deviceMessageDecoder = deviceMessageDecoder;
    }

    public SimpleChannelDecoderAdapter(Class<? extends ByteBuf> inboundMessageType, DeviceMessageDecoder deviceMessageDecoder) {
        super(inboundMessageType);
        this.deviceMessageDecoder = deviceMessageDecoder;
    }

    public SimpleChannelDecoderAdapter(Class<? extends ByteBuf> inboundMessageType, boolean autoRelease, DeviceMessageDecoder deviceMessageDecoder) {
        super(inboundMessageType, autoRelease);
        this.deviceMessageDecoder = deviceMessageDecoder;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, ByteBuf msg) throws Exception {
        final AbstractMessage proxy = deviceMessageDecoder.proxy(ctx, msg);
        if(proxy != null) {
            ctx.fireChannelRead(proxy);
        }
    }
}
