package com.iteaj.network.codec;

import com.iteaj.network.AbstractMessage;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;

public interface IotDecoder {

    Class<AbstractMessage> getClazz();

    AbstractMessage decode(ChannelHandlerContext ctx, ByteBuf in) throws Exception;
}
