package com.iteaj.network.test.client.line;

import com.iteaj.iot.client.ClientComponent;
import com.iteaj.iot.client.IotNettyClient;
import io.netty.channel.ChannelInboundHandler;

public class LineNettyClient extends IotNettyClient {

    public LineNettyClient(ClientComponent clientComponent) {
        super(clientComponent);
    }

    @Override
    public int getPort() {
        return 15800;
    }

    @Override
    public String getHost() {
        return "127.0.0.1";
    }

    @Override
    protected ChannelInboundHandler initClientRequestDecoder() {
        return new LineClientProtocolDecoder(512);
    }
}
