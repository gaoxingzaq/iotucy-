package com.iteaj.network.test.server.line;

import com.iteaj.network.AbstractProtocol;
import com.iteaj.network.Message;
import com.iteaj.network.config.DeviceProperties;
import com.iteaj.network.server.component.LineBasedFrameDecoderComponentAdapter;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;

/**
 * 测试基于换行符的解码器组件
 * @see com.iteaj.network.server.component.LineBasedFrameDecoderComponentAdapter
 */
public class LineBasedFrameDecoderComponent extends LineBasedFrameDecoderComponentAdapter<LineMessage> {

    public LineBasedFrameDecoderComponent(DeviceProperties deviceProperties) {
        super(deviceProperties, 1024);
    }

    @Override
    public AbstractProtocol getProtocol(LineMessage message) {
        Message.MessageHead head = message.getHead();
        LineProtocolType tradeType = head.getTradeType();


        return null;
    }

    @Override
    public String desc() {
        return "测试基于换行符实现的解码器组件[LineBasedFrameDecoder]";
    }

    @Override
    public String name() {
        return "换行符解码组件";
    }

    @Override
    public LineMessage decode(ChannelHandlerContext ctx, ByteBuf in) throws Exception {
        final int readableBytes = in.readableBytes();
        byte[] message = new byte[readableBytes];

        in.readBytes(message);
        return new LineMessage(message);
    }
}
