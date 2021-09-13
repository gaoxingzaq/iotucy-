package com.iteaj.iot.gateway.tcp.client;

import com.iteaj.iot.client.ClientComponent;
import com.iteaj.iot.client.TcpSocketClient;
import com.iteaj.iot.codec.adapter.LengthFieldBasedFrameMessageDecoderAdapter;
import com.iteaj.iot.config.ConnectProperties;
import io.netty.channel.ChannelInboundHandler;

/**
 * create time: 2021/9/12
 *  网关模块的Tcp客户端
 * @author iteaj
 * @since 1.0
 */
public class GatewayTcpClient extends TcpSocketClient {

    private int maxFrameLength;

    public GatewayTcpClient(GatewayTcpClientComponent clientComponent, ConnectProperties config) {
        super(clientComponent, config);
    }

    @Override
    protected ChannelInboundHandler createProtocolDecoder() {
        return new LengthFieldBasedFrameMessageDecoderAdapter(0, 0, 0);
    }
}
