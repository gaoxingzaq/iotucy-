package com.iteaj.iot.server;

import com.iteaj.iot.ChannelManager;
import com.iteaj.iot.FrameworkManager;
import com.iteaj.iot.IotThreadManager;
import com.iteaj.iot.ProtocolException;
import com.iteaj.iot.codec.adapter.SocketMessageDecoderDelegation;
import com.iteaj.iot.codec.filter.CombinedFilter;
import com.iteaj.iot.config.ConnectProperties;
import com.iteaj.iot.server.codec.DeviceProtocolEncoder;
import com.iteaj.iot.server.handle.EventManagerHandler;
import com.iteaj.iot.server.handle.ProtocolBusinessHandler;
import com.iteaj.iot.server.manager.DefaultChannelManager;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.channel.*;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.timeout.IdleStateHandler;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static com.iteaj.iot.CoreConst.*;

/**
 * 设备的服务端组件基于TCP协议
 * 一种类型的设备(需要独立端口的)对应一套服务端组件
 */
public abstract class TcpServerComponent<M extends ServerMessage> extends SocketServerComponent<M, ByteBuf> {

    public TcpServerComponent(ConnectProperties connectProperties) {
        super(connectProperties);
    }

    public TcpServerComponent(ConnectProperties connectProperties, CombinedFilter filter) {
        super(connectProperties, filter);
    }

    public ChannelManager getDeviceManager() {
        return super.getDeviceManager();
    }

    /**
     * 客户端连接通道是否已经关闭
     * @param equipCode
     * @return
     */
    public boolean isClose(String equipCode) {
        Channel channel = this.getDeviceManager().find(equipCode);
        if(channel == null) {
            return true;
        } else {
            return !channel.isActive();
        }
    }

    protected ServerBootstrap initParentChannel() {
        IotThreadManager threadManager = IotThreadManager.instance();
        return new ServerBootstrap()
            .group(threadManager.getBossGroup(), threadManager.getWorkerGroup())
            .handler(new LoggingHandler(threadManager.getProperties().getLevel()))
            .channel(NioServerSocketChannel.class)
            .childHandler(new ChannelInitializer<SocketChannel>() {
                @Override
                public void initChannel(SocketChannel ch) throws Exception {
                    ChannelPipeline p = ch.pipeline();

                    int port = ch.parent().localAddress().getPort();
                    TcpServerComponent.this.doInitChildChannel(ch, p, port);
                }
            });
    }

    protected void doInitChildChannel(SocketChannel ch, ChannelPipeline p, int port) {
        TcpServerComponent serverComponent = this;

        // 设置编码器
        p.addFirst(SERVER_ENCODER_HANDLER, DeviceProtocolEncoder.getInstance());

        // 设置解码器
        final ChannelInboundHandlerAdapter decoder = serverComponent.getMessageDecoder();
        if(decoder == null) {
            throw new ProtocolException("未指定设备报文解码器：" + serverComponent.getName());
        }

        if(decoder instanceof SocketMessageDecoderDelegation) {
            if(((SocketMessageDecoderDelegation<?>) decoder).getDelegation() == null) {
                ((SocketMessageDecoderDelegation<?>) decoder).setDelegation(serverComponent);
            }
        }

        p.addFirst(SERVER_DECODER_HANDLER, decoder);

        // 有一个值设定, 就启用
        final ConnectProperties config = serverComponent.config();
        if(config.getReaderIdleTime() > 0 || config.getAllIdleTime() > 0
                || config.getWriterIdleTime() > 0) {
            p.addLast(IDLE_STATE_EVENT_HANDLER, new IdleStateHandler(config.getReaderIdleTime()
                    , config.getWriterIdleTime(), config.getAllIdleTime(), TimeUnit.SECONDS));
        }

        // 新增事件管理处理
        final EventManagerHandler instance = EventManagerHandler.getInstance();
        if(p.get(IDLE_STATE_EVENT_HANDLER) != null) { // 如果有启用超时处理
            p.addAfter(IDLE_STATE_EVENT_HANDLER, EVENT_MANAGER_HANDLER, instance);
        } else {
            p.addLast(EVENT_MANAGER_HANDLER, instance);
        }

        // 最后设置业务处理器
        p.addLast(SERVER_SERVICE_HANDLER, ProtocolBusinessHandler.getInstance());

        // 自定义处理器
        serverComponent.doInitChannel(p);
    }

    /**
     * 关闭指定设备编号的连接
     * @param equipCode
     * @return
     */
    public Optional<ChannelFuture> close(String equipCode) {
        return Optional.ofNullable(DefaultChannelManager.close(equipCode, getMessageClass()));
    }

    @Override
    protected ChannelManager createDeviceManager() {
        return new DefaultChannelManager(getName(), IotThreadManager.instance().getDeviceManageEventExecutor());
    }
}
