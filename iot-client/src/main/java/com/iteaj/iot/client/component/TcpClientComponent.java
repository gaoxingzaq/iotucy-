package com.iteaj.iot.client.component;

import com.iteaj.iot.client.TcpSocketClient;
import com.iteaj.network.client.ClientMessage;
import com.iteaj.network.client.MultiClientManager;
import com.iteaj.network.config.ConnectProperties;

public abstract class TcpClientComponent<M extends ClientMessage> extends SocketClientComponent<M> {

    public TcpClientComponent(ConnectProperties config) {
        super(config);
    }

    public TcpClientComponent(ConnectProperties config, MultiClientManager clientManager) {
        super(config, clientManager);
    }

    public abstract TcpSocketClient createNewClient(ConnectProperties config);
}
