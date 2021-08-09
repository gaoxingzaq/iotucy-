package com.iteaj.network.server.protocol;

import com.iteaj.network.AbstractMessage;
import com.iteaj.network.protocol.CommonProtocolType;
import com.iteaj.network.server.ServerMessage;

import java.io.IOException;

/**
 * 此协议将不做任何处理
 */
public class NoneDealProtocol extends PlatformRequestProtocol<ServerMessage> {

    private static NoneDealProtocol instance;

    protected NoneDealProtocol(ServerMessage message) {
        this.requestMessage = message;
    }

    public static NoneDealProtocol getInstance(ServerMessage message) {
        if(instance != null) return instance;

        instance = new NoneDealProtocol(message);

        return instance;
    }

    @Override
    protected ServerMessage doBuildRequestMessage() throws IOException {
        return null;
    }

    @Override
    protected ServerMessage resolverResponseMessage(ServerMessage message) {
        return null;
    }

    @Override
    public CommonProtocolType protocolType() {
        return CommonProtocolType.NoneMap;
    }
}
