package com.iteaj.iot.server.component;

import com.iteaj.iot.SocketMessage;
import com.iteaj.iot.codec.adapter.FixedLengthFrameDecoderAdapter;
import com.iteaj.iot.config.ConnectProperties;
import com.iteaj.iot.server.ServerMessage;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.FixedLengthFrameDecoder;

/**
 * 固定长度解码器组件
 * @param <M>
 */
public abstract class FixedLengthFrameDecoderComponent<M extends ServerMessage> extends SocketDecoderComponent<M> {

    private int frameLength;

    public FixedLengthFrameDecoderComponent(ConnectProperties connectProperties, int frameLength) {
        super(connectProperties);
        this.frameLength = frameLength;
    }

    @Override
    public ChannelInboundHandlerAdapter getMessageDecoder() {
        return new FixedLengthFrameDecoderAdapter(this.frameLength) {
            @Override
            public Class<? extends SocketMessage> getMessageClass() {
                return FixedLengthFrameDecoderComponent.this.getMessageClass();
            }
        };
    }
}
