package com.iteaj.network.test.server.fixed;

import com.iteaj.network.DeviceManager;
import com.iteaj.network.IotServeBootstrap;
import com.iteaj.network.Message;
import com.iteaj.network.ProtocolType;
import com.iteaj.network.server.manager.DevicePipelineManager;
import com.iteaj.network.server.protocol.ClientInitiativeProtocol;
import com.iteaj.network.test.MessageCreator;
import com.iteaj.network.test.TestProtocolType;

public class FixedLengthClientRequestProtocol extends ClientInitiativeProtocol<FixedLengthServerMessage> {

    public FixedLengthClientRequestProtocol(FixedLengthServerMessage requestMessage) {
        super(requestMessage);
    }

    @Override
    protected FixedLengthServerMessage doBuildResponseMessage() {
        Message.MessageHead head = requestMessage().getHead();
        String equipCode = head.getEquipCode();
        String messageId = head.getMessageId();
        DevicePipelineManager instance = DevicePipelineManager.getInstance();
        return MessageCreator.buildFixedLengthServerMessage(equipCode, messageId, instance.size(), head.getTradeType());
    }

    @Override
    protected void doBuildRequestMessage(FixedLengthServerMessage requestMessage) {

    }

    @Override
    public ProtocolType protocolType() {
        return TestProtocolType.CIReq;
    }
}
