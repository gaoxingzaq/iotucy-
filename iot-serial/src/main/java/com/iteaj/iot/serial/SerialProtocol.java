package com.iteaj.iot.serial;

import com.iteaj.iot.ProtocolException;
import com.iteaj.iot.client.AbstractClientProtocol;
import com.iteaj.iot.client.IotClient;

public class SerialProtocol extends AbstractClientProtocol<SerialMessage> {

    @Override
    public <T> T protocolType() {
        return null;
    }

    @Override
    public AbstractClientProtocol buildRequestMessage() {
        return null;
    }

    @Override
    public AbstractClientProtocol buildResponseMessage() {
        return null;
    }

    @Override
    public IotClient getIotClient() throws ProtocolException {
        return null;
    }
}
