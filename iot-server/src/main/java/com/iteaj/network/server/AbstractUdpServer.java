package com.iteaj.network.server;

import com.iteaj.network.config.ConnectProperties;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelPipeline;

public abstract class AbstractUdpServer implements IotSocketServer {

    private ConnectProperties config;

    public AbstractUdpServer(int port) {
        this.config = new ConnectProperties(port);
    }

    public AbstractUdpServer(ConnectProperties config) {
        this.config = config;
    }

    @Override
    public int port() {
        return this.config.getPort();
    }

    @Override
    public ConnectProperties config() {
        return this.config;
    }

    @Override
    public void initChannelPipeline(ChannelPipeline pipeline) {
        pipeline.addFirst(getMessageDecoder());
    }

    /**
     * 返回设备解码器
     * @return
     */
    public abstract ChannelInboundHandlerAdapter getMessageDecoder();
}
