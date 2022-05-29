package com.iteaj.iot.server.udp;

import com.iteaj.iot.server.ServerMessage;
import com.iteaj.iot.udp.UdpMessage;

import java.net.InetSocketAddress;

public abstract class UdpServerMessage extends ServerMessage implements UdpMessage {

    private InetSocketAddress sender;
    private InetSocketAddress recipient;

    public UdpServerMessage(byte[] message) {
        super(message);
    }

    public UdpServerMessage(MessageHead head, InetSocketAddress recipient) {
        super(head);
        this.recipient = recipient;
    }

    public UdpServerMessage(MessageHead head, MessageBody body, InetSocketAddress recipient) {
        super(head, body);
        this.recipient = recipient;
    }

    public UdpServerMessage(MessageHead head, InetSocketAddress sender, InetSocketAddress recipient) {
        super(head);
        this.sender = sender;
        this.recipient = recipient;
    }

    public UdpServerMessage(MessageHead head, MessageBody body, InetSocketAddress sender, InetSocketAddress recipient) {
        super(head, body);
        this.sender = sender;
        this.recipient = recipient;
    }

    @Override
    public InetSocketAddress getSender() {
        return sender;
    }

    @Override
    public UdpServerMessage setSender(InetSocketAddress sender) {
        this.sender = sender;
        return this;
    }

    @Override
    public InetSocketAddress getRecipient() {
        return recipient;
    }

    @Override
    public UdpServerMessage setRecipient(InetSocketAddress recipient) {
        this.recipient = recipient;
        return this;
    }
}
