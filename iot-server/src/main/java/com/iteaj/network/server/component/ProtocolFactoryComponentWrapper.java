package com.iteaj.network.server.component;

import com.iteaj.network.AbstractMessage;
import com.iteaj.network.AbstractProtocol;
import com.iteaj.network.IotProtocolFactory;
import com.iteaj.network.ProtocolFactory;

public class ProtocolFactoryComponentWrapper<M extends AbstractMessage> extends ProtocolFactory<M> {

    private IotProtocolFactory iotProtocolFactory;

    public ProtocolFactoryComponentWrapper(IotProtocolFactory iotProtocolFactory) {
        this.iotProtocolFactory = iotProtocolFactory;
    }

    @Override
    public AbstractProtocol getProtocol(M message) {
        return iotProtocolFactory.getProtocol(message);
    }
}
