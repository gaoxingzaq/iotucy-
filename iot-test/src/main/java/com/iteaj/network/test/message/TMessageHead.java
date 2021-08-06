package com.iteaj.network.test.message;

import com.iteaj.network.ProtocolType;
import com.iteaj.network.message.DefaultMessageHead;
import com.iteaj.network.message.DeviceMessageHead;
import com.iteaj.network.test.TestProtocolType;

public class TMessageHead extends DefaultMessageHead {

    public TMessageHead(byte[] message) {
        super(message);
    }

    public TMessageHead(String messageId, String equipCode, ProtocolType tradeType) {
        super(messageId, equipCode, tradeType);
    }

    @Override
    public TestProtocolType getTradeType() {
        return (TestProtocolType) super.getTradeType();
    }
}
