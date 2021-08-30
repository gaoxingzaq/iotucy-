package com.iteaj.network.test.client.fixed;

import com.iteaj.iot.client.protocol.ClientInitiativeProtocol;
import com.iteaj.network.test.TestProtocolType;

public class FixedLengthRequestProtocol extends ClientInitiativeProtocol<FixedLengthClientMessage> {

    private FixedLengthClientMessage requestMessage;

    public FixedLengthRequestProtocol(FixedLengthClientMessage requestMessage) {
        this.requestMessage = requestMessage;
    }

    @Override
    protected FixedLengthClientMessage doBuildRequestMessage() {
        return this.requestMessage;
    }

    @Override
    public void doBuildResponseMessage(FixedLengthClientMessage responseMessage) {

    }

    @Override
    public TestProtocolType protocolType() {
        return TestProtocolType.CIReq;
    }
}
