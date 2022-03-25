package com.iteaj.iot.test.client.breaker;

import com.iteaj.iot.client.protocol.ClientInitiativeProtocol;
import com.iteaj.iot.message.DefaultMessageBody;
import com.iteaj.iot.message.DefaultMessageHead;
import com.iteaj.iot.test.BreakerProtocolType;
import com.iteaj.iot.test.MessageCreator;

/**
 * 数据推送协议
 */
public class DataPushProtocol extends ClientInitiativeProtocol<BreakerClientMessage> {

    private String deviceSn;

    public DataPushProtocol(String deviceSn) {
        this.deviceSn = deviceSn;
    }

    @Override
    protected BreakerClientMessage doBuildRequestMessage() {
        DefaultMessageBody messageBody = MessageCreator.buildDataCollectBody();

        DefaultMessageHead messageHead = MessageCreator.buildBreakerHeader(Long
                .valueOf(this.deviceSn), messageBody.getLength(), this.protocolType());

        return new BreakerClientMessage(messageHead, messageBody);
    }

    @Override
    public void doBuildResponseMessage(BreakerClientMessage responseMessage) {

    }

    @Override
    public BreakerProtocolType protocolType() {
        return BreakerProtocolType.PushData;
    }
}
