package com.iteaj.network.codec;

import com.iteaj.network.Message;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

/**
 * @see io.netty.channel.ChannelHandler.Sharable 如果是线程安全可以使用
 */
public class SimpleChannelDecoderWrapper extends SimpleChannelInboundHandler<ByteBuf> {

    private DeviceMessageDecoder deviceMessageDecoder;

    public SimpleChannelDecoderWrapper(DeviceMessageDecoder deviceMessageDecoder) {
        this.deviceMessageDecoder = deviceMessageDecoder;
    }

    public SimpleChannelDecoderWrapper(boolean autoRelease, DeviceMessageDecoder deviceMessageDecoder) {
        super(autoRelease);
        this.deviceMessageDecoder = deviceMessageDecoder;
    }

    public SimpleChannelDecoderWrapper(Class<? extends ByteBuf> inboundMessageType, DeviceMessageDecoder deviceMessageDecoder) {
        super(inboundMessageType);
        this.deviceMessageDecoder = deviceMessageDecoder;
    }

    public SimpleChannelDecoderWrapper(Class<? extends ByteBuf> inboundMessageType, boolean autoRelease, DeviceMessageDecoder deviceMessageDecoder) {
        super(inboundMessageType, autoRelease);
        this.deviceMessageDecoder = deviceMessageDecoder;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, ByteBuf msg) throws Exception {
        try {
            final Message proxy = deviceMessageDecoder.proxy(ctx, msg);
            if(proxy != null) {
                ctx.fireChannelRead(proxy);
            }
        } catch (Exception e) {
            ctx.fireExceptionCaught(e);
        }
    }
}
