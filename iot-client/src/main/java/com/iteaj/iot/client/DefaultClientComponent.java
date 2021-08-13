package com.iteaj.iot.client;

import com.iteaj.network.IotProtocolFactory;
import com.iteaj.network.client.ClientMessage;
import com.iteaj.network.codec.IotMessageDecoder;
import com.iteaj.network.config.ConnectProperties;
import io.netty.channel.ChannelInboundHandler;

public class DefaultClientComponent extends TcpClientComponent {

    private String name;
    private String desc;
    private SocketClient socketClient;
    private IotProtocolFactory protocolFactory;
    private Class<? extends ClientMessage> messageClass;

    public DefaultClientComponent(SocketClient socketClient
            , IotProtocolFactory protocolFactory, Class<? extends ClientMessage> messageClass) {
        this(messageClass.getSimpleName(), messageClass.getSimpleName(), socketClient, protocolFactory, messageClass);
    }

    public DefaultClientComponent(String name, String desc, SocketClient socketClient
            , IotProtocolFactory protocolFactory, Class<? extends ClientMessage> messageClass) {
        this.name = name;
        this.desc = desc;
        this.socketClient = socketClient;
        this.messageClass = messageClass;
        this.protocolFactory = protocolFactory;
        if(this.socketClient.getClientComponent() == null) {
            this.socketClient.setClientComponent(this);
        }
    }

    @Override
    protected SocketClient createClient() {
        return this.socketClient;
    }

    @Override
    protected IotProtocolFactory createProtocolFactory() {
        return this.protocolFactory;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public String getDesc() {
        return this.desc;
    }

    @Override
    public Class<? extends ClientMessage> getMessageClass() {
        return this.messageClass;
    }

    public TcpClientComponent setName(String name) {
        this.name = name;
        return this;
    }

    public TcpClientComponent setDesc(String desc) {
        this.desc = desc;
        return this;
    }
}
