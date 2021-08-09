package com.iteaj.iot.client.json;

import com.iteaj.network.AbstractProtocol;
import com.iteaj.network.ProtocolFactory;
import com.iteaj.network.proxy.AppClientMessage;

public class AppClientFactory extends ProtocolFactory<AppClientMessage> {

    @Override
    public AbstractProtocol getProtocol(AppClientMessage message) {
        String messageId = message.getMessageId();
        AbstractProtocol remove = remove(messageId);

        return remove;
    }
}
