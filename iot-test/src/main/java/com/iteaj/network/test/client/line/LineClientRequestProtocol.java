package com.iteaj.network.test.client.line;

import com.iteaj.iot.client.ClientRequestProtocol;
import com.iteaj.network.test.TestProtocolType;
import com.iteaj.network.test.message.TMessageHead;
import com.iteaj.network.test.message.line.LineMessageBody;
import com.iteaj.network.test.message.line.LineMessageHead;

import java.util.UUID;

public class LineClientRequestProtocol extends ClientRequestProtocol<LineClientMessage> {

    @Override
    protected LineClientMessage doBuildRequestMessage() {
        String uuid = UUID.randomUUID().toString();
        LineMessageHead messageHead = LineMessageHead.build(uuid, uuid, TestProtocolType.CIReq);
        return new LineClientMessage(messageHead, LineMessageBody.build());
    }

    @Override
    public void doBuildResponseMessage(LineClientMessage message) {

    }

    @Override
    public TestProtocolType protocolType() {
        return TestProtocolType.CIReq;
    }
}
