package com.iteaj.network.test.client.fixed;

import com.iteaj.iot.client.TcpSocketClient;
import com.iteaj.network.ProtocolException;
import com.iteaj.network.client.ClientComponent;
import com.iteaj.network.codec.adapter.FixedLengthFrameDecoderAdapter;
import com.iteaj.network.config.ConnectProperties;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInboundHandler;

import java.util.concurrent.TimeUnit;

public class FixedLengthClient extends TcpSocketClient {

    public FixedLengthClient(ClientComponent clientComponent, ConnectProperties config) {
        super(clientComponent, config);
    }

    @Override
    protected ChannelInboundHandler getClientProtocolDecoder() {
        return new FixedLengthFrameDecoderAdapter(56);
    }

    @Override
    public void successCallback(ChannelFuture future) {
        future.channel().eventLoop().scheduleAtFixedRate(() -> {
            try {
                String shortText = future.channel().id().asShortText();
                new FixedLengthRequestProtocol(FixedLengthClientMessage.buildHeart(shortText)).timeout(0).request();
            } catch (ProtocolException e) {
                e.printStackTrace();
            }
        }, 30, 30, TimeUnit.SECONDS);
    }
}
