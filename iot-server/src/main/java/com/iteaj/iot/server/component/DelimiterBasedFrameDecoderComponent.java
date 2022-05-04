package com.iteaj.iot.server.component;

import com.iteaj.iot.SocketMessage;
import com.iteaj.iot.codec.adapter.DelimiterBasedFrameMessageDecoderAdapter;
import com.iteaj.iot.config.ConnectProperties;
import com.iteaj.iot.server.DeviceServerComponent;
import com.iteaj.iot.server.ServerMessage;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.DelimiterBasedFrameDecoder;

import java.util.List;

/**
 * create time: 2021/2/22
 *  适配{@link DelimiterBasedFrameDecoder}解码器到服务组件{@link DeviceServerComponent}
 * @author iteaj
 * @since 1.0
 */
public abstract class DelimiterBasedFrameDecoderComponent<M extends ServerMessage> extends SocketDecoderComponent<M> {

    private final ByteBuf[] delimiters;
    private final int maxFrameLength;
    private final boolean stripDelimiter;
    private final boolean failFast;

    public DelimiterBasedFrameDecoderComponent(ConnectProperties connectProperties, int maxFrameLength, ByteBuf delimiter) {
        this(connectProperties, maxFrameLength, true, delimiter);
    }

    public DelimiterBasedFrameDecoderComponent(ConnectProperties connectProperties, int maxFrameLength, boolean stripDelimiter, ByteBuf delimiter) {
        this(connectProperties, maxFrameLength, stripDelimiter, true, delimiter);
    }

    public DelimiterBasedFrameDecoderComponent(ConnectProperties connectProperties, int maxFrameLength, boolean stripDelimiter, boolean failFast, ByteBuf delimiter) {
        super(connectProperties);
        this.maxFrameLength = maxFrameLength;
        this.delimiters = new ByteBuf[]{delimiter};
        this.stripDelimiter = stripDelimiter;
        this.failFast = failFast;
    }

    @Override
    public ChannelInboundHandlerAdapter getMessageDecoder() {
        return new DelimiterBasedFrameMessageDecoderAdapter(maxFrameLength, stripDelimiter, failFast, this.delimiters) {
            @Override
            public Class<? extends SocketMessage> getMessageClass() {
                return DelimiterBasedFrameDecoderComponent.this.getMessageClass();
            }
        };
    }

    @Override
    public List<M> decodes(ChannelHandlerContext ctx, ByteBuf in) throws Exception {
        throw new UnsupportedOperationException("不支持此方法, 请使用方法：DeviceMessageDecoder.decode(ctx, in)");
    }

}
