package com.iteaj.iot.gateway.tcp.client;

import com.iteaj.iot.AbstractProtocol;
import com.iteaj.iot.client.TcpSocketClient;
import com.iteaj.iot.client.component.TcpClientComponent;
import com.iteaj.iot.config.ConnectProperties;

/**
 * create time: 2021/9/12
 *
 * @author iteaj
 * @since 1.0
 */
public class GatewayTcpClientComponent extends TcpClientComponent<GatewayTcpClientMessage> {

    public GatewayTcpClientComponent(ConnectProperties config) {
        super(config);
    }

    @Override
    public TcpSocketClient createNewClient(ConnectProperties config) {
        return new GatewayTcpClient(this, config);
    }

    @Override
    public String getName() {
        return null;
    }

    @Override
    public String getDesc() {
        return null;
    }

    @Override
    public AbstractProtocol getProtocol(GatewayTcpClientMessage message) {
        return null;
    }
}
