package com.iteaj.iot.client.json;

import com.iteaj.network.client.ClientComponent;
import com.iteaj.iot.client.tcp.TcpSocketClient;
import com.iteaj.network.proxy.AppClientUtil;
import com.iteaj.network.config.ConnectProperties;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInboundHandler;

import java.util.concurrent.TimeUnit;

public class IotAppClient extends TcpSocketClient {

    public IotAppClient(String host, int port, ClientComponent clientComponent) {
        super(clientComponent, new ConnectProperties(host, port));
    }

    @Override
    protected ChannelInboundHandler getClientProtocolDecoder() {
        return new AppClientProtocolDecoder();
    }

    @Override
    public void successCallback(ChannelFuture future) {
        // 每隔30秒发送一次心跳
        future.channel().eventLoop().scheduleWithFixedDelay(()->{
            AppClientProtocol.buildRequestProtocol(AppClientUtil.getHeartMessage(null)).request();
        }, 0, 30, TimeUnit.SECONDS);
    }
}
