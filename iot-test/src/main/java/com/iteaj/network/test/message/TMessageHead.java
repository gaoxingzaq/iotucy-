package com.iteaj.network.test.message;

import com.iteaj.network.ProtocolType;
import com.iteaj.network.message.DeviceMessageHead;
import com.iteaj.network.test.TestProtocolType;

public class TMessageHead extends DeviceMessageHead {

    public TMessageHead(byte[] message, String messageId, String equipCode, ProtocolType tradeType) {
        super(message, messageId, equipCode, tradeType);
    }

    @Override
    public TestProtocolType getTradeType() {
        return super.getTradeType();
    }
}
