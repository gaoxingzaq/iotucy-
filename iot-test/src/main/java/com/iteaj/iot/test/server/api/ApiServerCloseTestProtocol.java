package com.iteaj.iot.test.server.api;

import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.server.protocol.ClientInitiativeProtocol;

public class ApiServerCloseTestProtocol extends ClientInitiativeProtocol<ApiTestServerMessage> {

    public ApiServerCloseTestProtocol(ApiTestServerMessage requestMessage) {
        super(requestMessage);
    }

    @Override
    protected ApiTestServerMessage doBuildResponseMessage() {
        return null;
    }

    @Override
    protected void doBuildRequestMessage(ApiTestServerMessage requestMessage) {

    }

    @Override
    public ProtocolType protocolType() {
        return ApiProtocolType.Close;
    }
}
