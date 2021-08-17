package com.iteaj.iot.client;

import com.iteaj.iot.client.codec.ClientProtocolEncoder;
import com.iteaj.iot.client.handle.ClientServiceHandler;
import com.iteaj.iot.client.protocol.ClientSocketProtocol;
import com.iteaj.network.ProtocolException;
import com.iteaj.network.client.ClientComponent;
import com.iteaj.network.client.IotClient;
import com.iteaj.network.codec.IotMessageDecoder;
import com.iteaj.network.config.ConnectProperties;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.ConnectException;
import java.net.NoRouteToHostException;
import java.util.concurrent.TimeUnit;

/**
 * client socket
 * @see TcpSocketClient
 * @see UdpSocketClient
 */
public abstract class SocketClient implements IotClient<NioEventLoopGroup> {

    private Channel channel;
    private Bootstrap bootstrap;
    private ConnectProperties config;
    private ClientComponent clientComponent;

    protected Logger logger = LoggerFactory.getLogger(getClass());

    public SocketClient(ConnectProperties config) {
        this.config = config;
    }

    public SocketClient(ClientComponent clientComponent, ConnectProperties config) {
        this.config = config;
        this.clientComponent = clientComponent;
        if(this.config == null) {
            throw new IllegalArgumentException("未指定连接配置[ConnectProperties]");
        }
    }

    public void init(NioEventLoopGroup clientGroup) {
        this.bootstrap = new Bootstrap().group(clientGroup)
                .channel(channel()).handler(new ChannelInitializer<Channel>() {
                    @Override
                    protected void initChannel(Channel channel) throws Exception {
                        SocketClient.this.channel = channel;
                        ChannelPipeline pipeline = channel.pipeline();

                        // 设置编解码器
                        ChannelInboundHandler decoder = getClientProtocolDecoder();
                        if(decoder instanceof IotMessageDecoder) {
                            Class messageClass = getClientComponent().getMessageClass();
                            if(((IotMessageDecoder) decoder).getMessageClass() == null) {
                                ((IotMessageDecoder) decoder).setMessageClass(messageClass);
                            }
                        }

                        pipeline.addFirst("ClientProtocolDecoder", decoder);
                        pipeline.addFirst("ClientProtocolEncoder", getClientProtocolEncoder());

                        // 自定义处理器
                        SocketClient.this.doInitChannel(channel);

                        // 业务处理器新增到最后
                        pipeline.addLast(new ClientServiceHandler(getClientComponent()));
                    }
                });

        this.doInitOptions(this.bootstrap);
    }

    @Override
    public void connect() {
        this.doConnect();
    }

    protected void doInitOptions(Bootstrap bootstrap) {
        bootstrap.option(ChannelOption.SO_KEEPALIVE, true);
    }

    protected abstract Class<? extends Channel> channel();

    /**
     * 获取客户端编号(设备编号等)
     * @return
     */
//    public abstract String getClientSn();

    /**
     * 连接配置
     * @return
     */
    public ConnectProperties getConfig() {
        return this.config;
    }

    @Override
    public int getPort() {
        return getConfig().getPort();
    }

    @Override
    public String getHost() {
        return getConfig().getHost();
    }

    protected void doConnect() {
        try {
            this.bootstrap.connect(getHost(), getPort()).addListener(future -> {
                connectLogger((ChannelFuture) future);
            });
        } catch (Exception e) {
            logger.error("客户端({}) 连接异常 - 远程主机: {}:{}", getClientComponent().getName(), this.getHost(), this.getPort(), e);
        }
    }

    protected void connectLogger(ChannelFuture future) {
        if (future.isSuccess()) {
            logger.info("客户端({}) 连接服务器成功 - 远程主机 {}:{}"
                    , getClientComponent().getName(), this.getHost(), this.getPort());

            this.successCallback(future);
        } else {
            Throwable cause = future.cause();
            logger.error("客户端({}) 连接服务器失败, {}秒后重新连接 - 远程主机 {}:{}", getClientComponent().getName()
                    , getClientComponent().getReconnectTime(), this.getHost(), this.getPort(), cause);

            this.reconnection(future.channel());
        }
    }

    /**
     * 断线重连
     * @see ClientComponent#getReconnectTime() 重连时间
     * @param channel
     */
    public void reconnection(Channel channel) {
        long reconnectTime = getClientComponent().getReconnectTime();
        if(reconnectTime > 0) {
            channel.eventLoop().schedule(()->{
                logger.warn("客户端({}) 再次尝试重连 - 远程主机 {}:{} - 重连时间：{}s"
                        , getClientComponent().getName(), this.getHost(), this.getPort(), reconnectTime);

                doConnect();
            }, reconnectTime, TimeUnit.SECONDS);
        }
    }

    /**
     * 同步链接
     * @see #successCallback(ChannelFuture) 将不会被调用
     * @param timeout
     * @return
     */
    public void doConnect(long timeout) throws ProtocolException {
        try {
            boolean await = this.getBootstrap().connect().sync().await(timeout, TimeUnit.SECONDS);
            if(!await) throw new ProtocolException("链接超时("+getClientComponent().getName()+") - " + getHost() + ":" + getPort());

            logger.info("客户端({}) 连接服务器成功 - 远程主机: {}:{}", getClientComponent().getName(), getHost(), getPort());
        } catch (InterruptedException e) {
            throw new ProtocolException("链接中断("+getClientComponent().getName()+") - " + getHost() + ":" + getPort(), e);
        } catch (Exception e) {
            Throwable cause = e.getCause();
            if(cause instanceof ConnectException) {
                throw new ProtocolException("服务端拒绝连接", cause);
            } else if(cause instanceof NoRouteToHostException) {
                throw new ProtocolException(e.getMessage(), cause);
            } else {
                throw new ProtocolException("连接服务器失败", e);
            }
        }
    }

    /**
     * 写出协议报文
     * @see ClientProtocolEncoder 协议编码器, 此处是真正写出报文的地方
     * @param clientProtocol
     * @return
     */
    public ChannelFuture writeAndFlush(ClientSocketProtocol clientProtocol) {
        return this.channel.writeAndFlush(clientProtocol);
    }

    public void successCallback(ChannelFuture future) { }

    protected void doInitChannel(Channel channel) { }

    /**
     * 解码器, 不能使用单例
     * @see io.netty.handler.codec.ByteToMessageDecoder 此对象的子类不能使用 {@link io.netty.channel.ChannelHandler.Sharable}
     * @return
     */
    protected abstract ChannelInboundHandler getClientProtocolDecoder();

    protected ChannelOutboundHandlerAdapter getClientProtocolEncoder() {
        return new ClientProtocolEncoder(getClientComponent());
    }

    public ClientComponent getClientComponent() {
        return clientComponent;
    }

    public void setClientComponent(ClientComponent clientComponent) {
        this.clientComponent = clientComponent;
    }

    public String getName() {
        return this.clientComponent.getName();
    }

    public Bootstrap getBootstrap() {
        return bootstrap;
    }

    public Channel getChannel() {
        return channel;
    }

    public void setChannel(Channel channel) {
        this.channel = channel;
    }
}
