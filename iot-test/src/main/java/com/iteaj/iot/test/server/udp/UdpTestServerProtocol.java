package com.iteaj.iot.test.server.udp;

import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.message.DefaultMessageHead;
import com.iteaj.iot.server.protocol.ServerInitiativeProtocol;
import com.iteaj.iot.test.TestProtocolType;

import java.io.IOException;
import java.net.InetSocketAddress;

public class UdpTestServerProtocol extends ServerInitiativeProtocol<UdpTestMessage> {

    private byte[] message;
    private String deviceSn;
    private InetSocketAddress recipient;

    public UdpTestServerProtocol(String deviceSn, byte[] message) {
        this.message = message;
        this.deviceSn = deviceSn;
    }

    public UdpTestServerProtocol(String deviceSn, byte[] message, InetSocketAddress recipient) {
        this.message = message;
        this.deviceSn = deviceSn;
        this.recipient = recipient;
    }

    @Override
    protected UdpTestMessage doBuildRequestMessage() throws IOException {
        DefaultMessageHead messageHead = new DefaultMessageHead(this.deviceSn, null, TestProtocolType.PIReq);
        messageHead.setMessage(this.message);
        return new UdpTestMessage(messageHead, recipient);
    }

    @Override
    protected void doBuildResponseMessage(UdpTestMessage message) {

    }

    @Override
    public ProtocolType protocolType() {
        return TestProtocolType.PIReq;
    }
}
