package com.iteaj.iot.test.client.data;

import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.client.protocol.ClientInitiativeProtocol;
import com.iteaj.iot.test.TestProtocolType;

/**
 * 数据推送协议
 */
public class DataPushProtocol extends ClientInitiativeProtocol<DataCollectClientMessage> {

    private String deviceSn;

    @Override
    protected DataCollectClientMessage doBuildRequestMessage() {
        return null; //new DataCollectClientMessage();
    }

    @Override
    public void doBuildResponseMessage(DataCollectClientMessage responseMessage) {

    }

    @Override
    public ProtocolType protocolType() {
        return TestProtocolType.CIReq;
    }
}
