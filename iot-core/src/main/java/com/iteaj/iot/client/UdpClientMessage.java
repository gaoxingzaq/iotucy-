package com.iteaj.iot.client;

import com.iteaj.iot.udp.UdpMessage;

import java.net.InetSocketAddress;

/**
 * 基于Udp协议的客户端报文
 */
public abstract class UdpClientMessage extends ClientMessage implements UdpMessage {

    private InetSocketAddress sender;
    private InetSocketAddress recipient;

    public UdpClientMessage(byte[] message) {
        super(message);
    }

    public UdpClientMessage(MessageHead head, InetSocketAddress sender, InetSocketAddress recipient) {
        super(head);
        this.sender = sender;
        this.recipient = recipient;
    }

    public UdpClientMessage(MessageHead head, MessageBody body, InetSocketAddress sender, InetSocketAddress recipient) {
        super(head, body);
        this.sender = sender;
        this.recipient = recipient;
    }

    @Override
    public InetSocketAddress getSender() {
        return this.sender;
    }

    @Override
    public UdpMessage setSender(InetSocketAddress sender) {
        this.sender = sender;
        return this;
    }

    @Override
    public InetSocketAddress getRecipient() {
        return this.recipient;
    }

    @Override
    public UdpMessage setRecipient(InetSocketAddress recipient) {
        this.recipient = recipient;
        return this;
    }
}
