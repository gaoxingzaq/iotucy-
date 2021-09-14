package com.iteaj.iot.client.proxy;

import com.iteaj.iot.client.ClientProperties;
import com.iteaj.iot.client.TcpSocketClient;
import com.iteaj.iot.client.ClientComponent;
import com.iteaj.iot.codec.adapter.LengthFieldBasedFrameMessageDecoderAdapter;
import com.iteaj.iot.proxy.ProxyClientMessage;
import com.iteaj.iot.utils.UniqueIdGen;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInboundHandler;

import java.nio.ByteOrder;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class ProxyClient extends TcpSocketClient {

    private String deviceSn;

    public ProxyClient(ClientComponent clientComponent, ClientProperties.ClientProxy config) {
        super(clientComponent, config);
        final String deviceSn = config.getDeviceSn();
        this.deviceSn = deviceSn != null ? deviceSn : UniqueIdGen.deviceSn();
    }

    @Override
    protected ChannelInboundHandler createProtocolDecoder() {
        ClientProperties.ClientProxy config = (ClientProperties.ClientProxy) getConfig();
        return new LengthFieldBasedFrameMessageDecoderAdapter(ByteOrder.LITTLE_ENDIAN, config.getMaxFrameLength()
                , 0, 4, 0, 4, true);
    }

    /**
     * 连接成功之后发送心跳包
     * @param future
     */
    @Override
    public void successCallback(ChannelFuture future) {
        ClientProperties.ClientProxy config = (ClientProperties.ClientProxy) getConfig();
        // 心跳周期大于0则启用心跳
        if(config.getHeart() > 0) {
            future.channel().eventLoop().scheduleAtFixedRate(() -> {
                try {
                    new ProxyClientProtocol(ProxyClientMessage.heart()).timeout(0).request();
                } catch (Exception e) {
                    logger.error("代理客户端心跳请求异常", e);
                }
            }, 30, config.getHeart(), TimeUnit.SECONDS);
        }
    }

    public String getDeviceSn() {
        return deviceSn;
    }
}
