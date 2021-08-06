package com.iteaj.network.server;

import com.iteaj.network.ProtocolException;
import com.iteaj.network.config.ConnectProperties;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelPipeline;
import io.netty.handler.timeout.IdleStateHandler;

import java.util.concurrent.TimeUnit;

public abstract class AbstractTcpServer implements IotSocketServer {

    private int port;
    private ConnectProperties config;

    /**
     * @see #AbstractTcpServer(ConnectProperties)
     * @param port
     */
    @Deprecated
    public AbstractTcpServer(int port) {
        this(new ConnectProperties(port));
    }

    public AbstractTcpServer(ConnectProperties serverConfig) {
        this.config = serverConfig;
        this.port = serverConfig.getPort();
    }

    @Override
    public int port() {
        return this.port;
    }

    @Override
    public ConnectProperties config() {
        return this.config;
    }

    @Override
    public void initChannelPipeline(ChannelPipeline p) {
        ChannelInboundHandlerAdapter adapter = getMessageDecoder();

        if(adapter == null) {
            throw new ProtocolException("未指定设备报文解码器");
        }

        p.addFirst("decoder", adapter);

        // 有一个值设定, 就启用
        if(config.getReaderIdleTime() > 0 || config.getAllIdleTime() > 0
                || config.getWriterIdleTime() > 0) {
            p.addLast("idleState", new IdleStateHandler(config.getReaderIdleTime()
                    , config.getWriterIdleTime(), config.getAllIdleTime(), TimeUnit.SECONDS));
        }
    }

}
