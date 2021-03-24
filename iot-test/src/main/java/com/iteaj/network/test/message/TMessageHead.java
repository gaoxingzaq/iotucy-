package com.iteaj.network.test.message;

import com.iteaj.network.ProtocolType;
import com.iteaj.network.message.DeviceMessageHead;

public class TMessageHead extends DeviceMessageHead {

    public TMessageHead(byte[] message, String messageId, String equipCode, ProtocolType tradeType) {
        super(message, messageId, equipCode, tradeType);
    }

    @Override
    public ProtocolType getTradeType() {
        return super.getTradeType();
    }
}
