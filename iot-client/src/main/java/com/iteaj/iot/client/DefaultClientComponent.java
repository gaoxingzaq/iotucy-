package com.iteaj.iot.client;

import com.iteaj.network.AbstractMessage;
import com.iteaj.network.AbstractProtocol;
import com.iteaj.network.IotProtocolFactory;
import com.iteaj.network.ProtocolFactory;
import com.iteaj.network.client.ClientMessage;
import com.iteaj.network.codec.IotDecoder;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;

public class DefaultClientComponent extends ClientComponent implements IotDecoder, IotProtocolFactory {
    @Override
    protected IotNettyClient createNettyClient() {
        return null;
    }

    @Override
    protected IotProtocolFactory createProtocolFactory() {
        return this;
    }

    @Override
    public String name() {
        return null;
    }

    @Override
    public Class<? extends ClientMessage> messageClass() {
        return null;
    }

    @Override
    public AbstractProtocol getProtocol(AbstractMessage message) {
        return null;
    }

    @Override
    public Object get(Object key) {
        return null;
    }

    @Override
    public Object add(Object key, Object val) {
        return null;
    }

    @Override
    public Object remove(Object key) {
        return null;
    }

    @Override
    public boolean isExists(Object key) {
        return false;
    }

    @Override
    public Object getStorage() {
        return null;
    }

    @Override
    public Class<AbstractMessage> getClazz() {
        return null;
    }

    @Override
    public AbstractMessage decode(ChannelHandlerContext ctx, ByteBuf in) throws Exception {
        return null;
    }
}
