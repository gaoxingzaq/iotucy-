package com.iteaj.iot.gateway.tcp.client;

import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.client.protocol.ClientInitiativeProtocol;
import com.iteaj.iot.gateway.GatewayProtocolType;

/**
 * 将客户端报文转发到目标服务器
 */
public class GatewayToTargetProtocol extends ClientInitiativeProtocol<GatewayTcpClientMessage> {

    @Override
    protected GatewayTcpClientMessage doBuildRequestMessage() {
        return null;
    }

    @Override
    public void doBuildResponseMessage(GatewayTcpClientMessage responseMessage) {

    }

    @Override
    public ProtocolType protocolType() {
        return GatewayProtocolType.ProxyToTarget;
    }
}
