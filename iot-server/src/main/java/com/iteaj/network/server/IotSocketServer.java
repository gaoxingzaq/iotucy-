package com.iteaj.network.server;

import com.iteaj.network.config.ConnectProperties;
import io.netty.bootstrap.AbstractBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelPipeline;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.util.StringUtils;

/**
 * 服务端套接字
 */
public interface IotSocketServer {

    /**
     * 监听的端口
     * @see #config()
     * @return
     */
    @Deprecated
    int port();

    /**
     * 服务端配置
     * @see ConnectProperties#getPort()
     * @see ConnectProperties#getHost()
     * @return
     */
    ConnectProperties config();

    /**
     * 开启监听端口并且绑定
     * @param sb
     */
    default void doBind(AbstractBootstrap sb, ApplicationContext context) {
        ChannelFuture bind;
        if(StringUtils.hasText(config().getHost())) {
            bind = sb.bind(config().getHost(), config().getPort());
        } else {
            bind = sb.bind(config().getPort());
        }

        // 绑定此设备要开启的端口
        bind.addListener(future -> {
            if(future.isSuccess()) {
                LOGGER.info("监听端口成功: {} - 设备: {}"
                        , this.port(), this.getClass().getSimpleName());
            } else {
                LOGGER.error("开启端口失败: {} - 设备: {} - 失败原因: {}", this.port()
                        , this.getClass().getSimpleName(), future.cause().getMessage(), future.cause());

                Throwable cause = future.cause();
                if(context instanceof ConfigurableApplicationContext) {
                    LOGGER.warn("开启端口失败: {}, 将关闭Spring Application", this.port(), cause);
                    if(((ConfigurableApplicationContext) context).isActive()) {
                        ((ConfigurableApplicationContext) context).close();
                        LOGGER.warn("关闭Spring Application: {} - 状态: 关闭完成", context.getApplicationName());
                    }
                }
            }
        });
    }

    /**
     * @param pipeline
     */
    void initChannelPipeline(ChannelPipeline pipeline);

    /**
     * 返回设备解码器
     * @return
     */
    ChannelInboundHandlerAdapter getMessageDecoder();

    Logger LOGGER = LoggerFactory.getLogger(IotSocketServer.class);
}
