package com.iteaj.iot.test.server.udp;

import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.message.DefaultMessageHead;
import com.iteaj.iot.server.protocol.ClientInitiativeProtocol;
import com.iteaj.iot.test.TestProtocolType;

import java.nio.charset.StandardCharsets;

public class UdpTestClientProtocol extends ClientInitiativeProtocol<UdpTestMessage> {

    public UdpTestClientProtocol(UdpTestMessage requestMessage) {
        super(requestMessage);
    }

    @Override
    protected UdpTestMessage doBuildResponseMessage() {
        DefaultMessageHead messageHead = new DefaultMessageHead(getEquipCode()
                , null, TestProtocolType.CIReq);
        messageHead.setMessage(requestMessage().getMessage());
        return new UdpTestMessage(messageHead, requestMessage().getSender());
    }

    @Override
    protected void doBuildRequestMessage(UdpTestMessage requestMessage) {
        new UdpTestServerProtocol(getEquipCode(), "请求".getBytes(StandardCharsets.UTF_8), requestMessage.getSender()).request();
    }

    @Override
    public ProtocolType protocolType() {
        return TestProtocolType.PIReq;
    }
}
