package com.iteaj.iot.client.tcp;

import com.iteaj.iot.client.protocol.SocketClientProtocol;
import com.iteaj.network.client.*;

public abstract class TcpClientProtocol<C extends ClientMessage> extends SocketClientProtocol<C> {

    @Override
    public TcpSocketClient getIotClient() {
        return (TcpSocketClient) super.getIotClient();
    }
}
