package com.iteaj.iot.server.component;

import com.iteaj.iot.AbstractProtocol;
import com.iteaj.iot.IotProtocolFactory;
import com.iteaj.iot.Protocol;
import com.iteaj.iot.ProtocolFactoryDelegation;
import com.iteaj.iot.codec.adapter.DatagramPacketDecoderAdapter;
import com.iteaj.iot.config.ConnectProperties;
import com.iteaj.iot.server.IotSocketServer;
import com.iteaj.iot.server.udp.UdpServerComponent;
import com.iteaj.iot.server.udp.UdpServerMessage;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelPipeline;

/**
 * 适配Udp DatagramPacket解码组件
 * @param <M>
 */
public abstract class DatagramPacketDecoderServerComponent<M extends UdpServerMessage>
        extends UdpServerComponent<M> implements IotSocketServer, IotProtocolFactory<M> {

    private ConnectProperties config;
    private ProtocolFactoryDelegation delegation;
    private DatagramPacketDecoderAdapter datagramPacketSimpleHandle;

    public DatagramPacketDecoderServerComponent(int port) {
        this(new ConnectProperties(port));
    }

    public DatagramPacketDecoderServerComponent(ConnectProperties config) {
        this.config = config;
        this.datagramPacketSimpleHandle = new DatagramPacketDecoderAdapter();
        this.delegation = new ProtocolFactoryDelegation(this, protocolTimeoutStorage());
    }

    @Override
    public abstract String getName();

    @Override
    public AbstractProtocol get(String key) {
        return this.delegation.get(key);
    }

    @Override
    public AbstractProtocol add(String key, Protocol val) {
        return this.delegation.add(key, val);
    }

    @Override
    public AbstractProtocol remove(String key) {
        return this.delegation.remove(key);
    }

    @Override
    public boolean isExists(String key) {
        return this.delegation.isExists(key);
    }

    @Override
    public Object getStorage() {
        return this.delegation.getStorage();
    }

    @Override
    public int port() {
        return this.config.getPort();
    }

    @Override
    public ConnectProperties config() {
        return this.config;
    }

    @Override
    public ChannelInboundHandlerAdapter getMessageDecoder() {
        return this.datagramPacketSimpleHandle;
    }

    @Override
    protected IotSocketServer createDeviceServer() {
        return this;
    }

    @Override
    protected IotProtocolFactory createProtocolFactory() {
        return this.delegation;
    }

    @Override
    public Protocol add(String key, Protocol protocol, long timeout) {
        return this.delegation.add(key, protocol, timeout);
    }

    @Override
    public void init(Object... args) {
        this.doInitChannel((ChannelPipeline) args[0]);
    }

    @Override
    public ChannelFuture writeAndFlush(String equipCode, Object msg, Object... args) {
        return super.writeAndFlush(equipCode, msg, args);
    }

    @Override
    public ChannelFuture writeAndFlush(String equipCode, Protocol protocol) {
        return super.writeAndFlush(equipCode, protocol);
    }
}
