package com.iteaj.network.server.component;

import com.iteaj.network.config.ConnectProperties;
import com.iteaj.network.message.UnParseBodyMessage;
import com.iteaj.network.server.DeviceServerComponent;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.LineBasedFrameDecoder;

/**
 * @see LineBasedFrameDecoder
 * @see DeviceServerComponent
 */
public abstract class LineBasedFrameDecoderComponentAdapter<M extends UnParseBodyMessage> extends SocketDecoderComponent<M> {

    private int maxLength;
    private boolean failFast;
    private boolean stripDelimiter;

    public LineBasedFrameDecoderComponentAdapter(ConnectProperties connectProperties, int maxLength) {
        this(connectProperties, maxLength, true, false);
    }

    public LineBasedFrameDecoderComponentAdapter(ConnectProperties connectProperties, int maxLength, boolean stripDelimiter, boolean failFast) {
        super(connectProperties);
        this.failFast = failFast;
        this.maxLength = maxLength;
        this.stripDelimiter = stripDelimiter;
    }

    @Override
    public ChannelInboundHandlerAdapter getMessageDecoder() {
        return new LineBasedFrameDecoderWrapper(this.maxLength, this.stripDelimiter, this.failFast);
    }

    protected class LineBasedFrameDecoderWrapper extends LineBasedFrameDecoder {

        public LineBasedFrameDecoderWrapper(int maxLength, boolean stripDelimiter, boolean failFast) {
            super(maxLength, stripDelimiter, failFast);
        }

        @Override
        protected Object decode(ChannelHandlerContext ctx, ByteBuf buffer) throws Exception {
            final Object decode = super.decode(ctx, buffer);
            if(decode instanceof ByteBuf) {
                try {
                    final M proxy = LineBasedFrameDecoderComponentAdapter.this.proxy(ctx, (ByteBuf) decode);
                    return proxy != null ? proxy : decode;
                } catch (Exception e) {
                    ctx.fireExceptionCaught(e);
                }
            }

            return decode;
        }
    }
}
