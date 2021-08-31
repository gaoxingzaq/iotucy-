package com.iteaj.network.test.client.fixed;

import com.iteaj.network.test.MultiClientInitiativeProtocol;
import com.iteaj.network.test.TestProtocolType;
import com.iteaj.network.utils.ByteUtil;

public class FixedLengthRequestProtocol extends MultiClientInitiativeProtocol<FixedLengthClientMessage> {

    /**
     * 当前服务器连接数量
     */
    private long clientNum;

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
        byte[] message = responseMessage.getMessage();
        this.clientNum = ByteUtil.bytesToLong(message, 20);
    }

    @Override
    public TestProtocolType protocolType() {
        return TestProtocolType.CIReq;
    }

    public long getClientNum() {
        return clientNum;
    }

    public void setClientNum(long clientNum) {
        this.clientNum = clientNum;
    }
}
