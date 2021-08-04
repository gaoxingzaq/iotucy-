package com.iteaj.iot.client;

import io.netty.channel.ChannelFuture;

public interface IotClient {

    int getPort();

    String getHost();

    ClientComponent getClientComponent();

    ChannelFuture writeAndFlush(ClientRequestProtocol clientRequestProtocol);
}
