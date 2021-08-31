package com.iteaj.network.test.client.fixed;

import com.iteaj.iot.client.TcpSocketClient;
import com.iteaj.network.client.ClientComponent;
import com.iteaj.network.codec.adapter.FixedLengthFrameDecoderAdapter;
import com.iteaj.network.config.ConnectProperties;
import com.iteaj.network.test.ClientSnGen;
import io.netty.channel.ChannelInboundHandler;

import java.util.function.Consumer;

import static com.iteaj.network.CoreConst.CLIENT_KEY;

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
