package com.iteaj.iot.test.client.fixed;

import com.iteaj.iot.client.TcpSocketClient;
import com.iteaj.iot.client.ClientComponent;
import com.iteaj.iot.codec.adapter.FixedLengthFrameDecoderAdapter;
import com.iteaj.iot.config.ConnectProperties;
import com.iteaj.iot.test.ClientSnGen;
import io.netty.channel.ChannelInboundHandler;

import java.util.function.Consumer;

public class FixedLengthClient extends TcpSocketClient {

    private long deviceSn;

    public FixedLengthClient(ClientComponent clientComponent, ConnectProperties config) {
        super(clientComponent, config);
        this.deviceSn = ClientSnGen.getClientSn();
    }

    @Override
    public void connect(Consumer<Boolean> consumer, long timeout) {
        this.doConnect(consumer == null ? (status) -> {
            if(status && getDeviceSn() > 0) {
                // 连接成功必须保存, 否则会出现获取不到客户端的情况
                getClientComponent().addClient(getDeviceSn() + "", this);
            }
        } : consumer, timeout);
    }

    @Override
    protected ChannelInboundHandler getClientProtocolDecoder() {
        return new FixedLengthFrameDecoderAdapter(28);
    }

    public long getDeviceSn() {
        return deviceSn;
    }
}
