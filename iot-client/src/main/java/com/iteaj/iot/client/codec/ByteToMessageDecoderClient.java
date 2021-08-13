package com.iteaj.iot.client.codec;

import com.iteaj.iot.client.TcpSocketClient;
import com.iteaj.network.codec.adapter.ByteToMessageDecoderAdapter;
import com.iteaj.network.config.ConnectProperties;

public abstract class ByteToMessageDecoderClient extends TcpSocketClient {

    public ByteToMessageDecoderClient(ConnectProperties config) {
        super(config);
    }

    @Override
    protected abstract ByteToMessageDecoderAdapter getClientProtocolDecoder();
}
