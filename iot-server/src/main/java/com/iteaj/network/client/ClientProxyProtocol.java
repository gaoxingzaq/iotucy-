package com.iteaj.network.client;

import com.iteaj.network.ProtocolType;
import com.iteaj.network.proxy.ProxyServerMessage;
import com.iteaj.network.server.protocol.ServerInitiativeProtocol;

import java.io.IOException;

public class ClientProxyProtocol extends ServerInitiativeProtocol<ProxyServerMessage> {

    @Override
    protected ProxyServerMessage doBuildRequestMessage() throws IOException {
        return null;
    }

    @Override
    protected void doBuildResponseMessage(ProxyServerMessage message) {

    }

    @Override
    public ProtocolType protocolType() {
        return null;
    }
}
