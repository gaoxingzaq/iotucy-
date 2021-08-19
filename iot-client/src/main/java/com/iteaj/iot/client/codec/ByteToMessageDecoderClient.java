package com.iteaj.iot.client.codec;

import com.iteaj.iot.client.TcpSocketClient;
import com.iteaj.network.client.ClientComponent;
import com.iteaj.network.codec.adapter.ByteToMessageDecoderAdapter;
import com.iteaj.network.config.ConnectProperties;

public abstract class ByteToMessageDecoderClient extends TcpSocketClient {

    public ByteToMessageDecoderClient(ClientComponent clientComponent, ConnectProperties config) {
        super(clientComponent, config);
    }

    @Override
    protected abstract ByteToMessageDecoderAdapter getClientProtocolDecoder();
}
