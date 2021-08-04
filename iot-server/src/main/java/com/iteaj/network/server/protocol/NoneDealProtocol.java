package com.iteaj.network.server.protocol;

import com.iteaj.network.AbstractMessage;
import com.iteaj.network.protocol.CommonProtocolType;

import java.io.IOException;

/**
 * 此协议将不做任何处理
 */
public class NoneDealProtocol extends PlatformRequestProtocol<AbstractMessage> {

    private static NoneDealProtocol instance;

    protected NoneDealProtocol(AbstractMessage message) {
        this.requestMessage = message;
    }

    public static NoneDealProtocol getInstance(AbstractMessage message) {
        if(instance != null) return instance;

        instance = new NoneDealProtocol(message);

        return instance;
    }

    @Override
    protected AbstractMessage doBuildRequestMessage() throws IOException {
        return null;
    }

    @Override
    protected AbstractMessage resolverResponseMessage(AbstractMessage message) {
        return null;
    }

    @Override
    public CommonProtocolType protocolType() {
        return CommonProtocolType.NoneMap;
    }
}
