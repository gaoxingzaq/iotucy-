package com.iteaj.iot;

import cn.hutool.json.JSONUtil;
import com.iteaj.iot.business.BusinessFactory;
import com.iteaj.iot.client.ClientProxyServerComponent;
import com.iteaj.iot.client.ClientProxyServerHandle;
import com.iteaj.iot.client.ClientHandleFactory;
import com.iteaj.iot.client.handle.ClientHandleBeanPostProcessor;
import com.iteaj.iot.config.ConnectProperties;
import com.iteaj.iot.server.*;
import com.iteaj.iot.server.codec.DeviceProtocolEncoder;
import com.iteaj.iot.server.handle.EventManagerHandler;
import com.iteaj.iot.server.handle.ProtocolBusinessHandler;
import com.iteaj.iot.server.manager.DevicePipelineManager;
import io.netty.bootstrap.AbstractBootstrap;
import io.netty.bootstrap.Bootstrap;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.epoll.EpollChannelOption;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioDatagramChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.timeout.IdleStateHandler;
import io.netty.util.concurrent.DefaultThreadFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.iteaj.iot.CoreConst.*;

/**
 * Create Date By 2017-09-06
 *  <h4>设备网络通信程序启动入口</h4>
 * @author teaj
 * @since 1.7
 */

@EnableConfigurationProperties(IotServerProperties.class)
public class IotServeBootstrap implements InitializingBean,DisposableBean
        , BeanFactoryAware, ApplicationListener<ContextRefreshedEvent> {

    @Autowired
    private IotServerProperties properties;
    public static BeanFactory BEAN_FACTORY; //spring bean factory
    protected static ApplicationContext applicationContext;
    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;
    @Autowired
    private DeviceManager deviceManager;

    private ServerBootstrap tcpBootstrap;

    @Autowired
    public DeviceProtocolEncoder protocolEncoder;
    @Autowired
    private ProtocolBusinessHandler protocolHandler;

    private static ServerComponentFactory COMPONENT_FACTORY;
    public static ServerProtocolHandleFactory BUSINESS_FACTORY;

    private static Logger logger = LoggerFactory.getLogger(IotServeBootstrap.class);

    @Override
    public void afterPropertiesSet() throws Exception {
        IotServeBootstrap.COMPONENT_FACTORY = BEAN_FACTORY.getBean(ServerComponentFactory.class);

        //初始化Netty服务
        initNettyServer();
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        IotServeBootstrap.applicationContext = event.getApplicationContext();

        try {
            IotServeBootstrap.BUSINESS_FACTORY = IotServeBootstrap.applicationContext.getBean(ServerProtocolHandleFactory.class);
            if(null == BUSINESS_FACTORY) {
                throw new IllegalArgumentException("找不到业务工厂：" + ServerProtocolHandleFactory.class.getName());
            }

            doBind(applicationContext);

            System.out.println("--------------------------------------------------------------------------------");
            System.out.println("                     STARTED IOT FRAMEWORK OF NETTY (V2.3.0)                    ");
            System.out.println("--------------------------------------------------------------------------------");
        } catch (Exception exception) {

            // 异常关闭应用上下文
            if(applicationContext instanceof ConfigurableApplicationContext) {
                ((ConfigurableApplicationContext) applicationContext).close();
            }
        }
    }

    /**
     * 开启netty服务器
     */
    protected IotServeBootstrap initNettyServer() {
        try {
            // Netty框架配置
            // ISS Iot Server Selector
            bossGroup = new NioEventLoopGroup(properties.getBossThreadNum(), new DefaultThreadFactory("ISS"));
            // ISW Iot Server Worker
            workerGroup = new NioEventLoopGroup(properties.getWorkerThreadNum(), new DefaultThreadFactory("ISW"));

            // 初始化tcp服务
            final List<DeviceServerComponent> serverComponents = COMPONENT_FACTORY.getServerComponents();
            if(!CollectionUtils.isEmpty(serverComponents)) {
                initTcpServe();

                // 所有组件初始化完成
                serverComponents.forEach(item -> item.finished());
            }

        } catch (Exception e) {
            logger.error("Nio服务端启动类未知异常：", e);
        }

        return this;
    }

    protected void initTcpServe() {
        tcpBootstrap = new ServerBootstrap().group(bossGroup, workerGroup)
                .channel(NioServerSocketChannel.class)
                .option(ChannelOption.SO_BACKLOG, 128)
                .childOption(ChannelOption.SO_KEEPALIVE, true)
                .handler(new LoggingHandler(properties.getLevel()))
                .childHandler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    public void initChannel(SocketChannel ch) throws Exception {
                        ChannelPipeline p = ch.pipeline();

                        int port = ch.localAddress().getPort();
                        IotServeBootstrap.this.doSocketChannelInitializer(ch, p, port);
                    }
                });
    }

    protected void doSocketChannelInitializer(SocketChannel ch, ChannelPipeline p, int port) {
        ServerComponent serverComponent = COMPONENT_FACTORY.getByPort(port);
        if(serverComponent instanceof DeviceServerComponent) {
            IotSocketServer iotSocketServer = serverComponent.deviceServer();
            if(iotSocketServer instanceof BeanFactoryAware) {
                ((BeanFactoryAware) iotSocketServer).setBeanFactory(BEAN_FACTORY);
            }

            serverComponent.init(p, ch);

            // 设置编码器
            p.addFirst(SERVER_ENCODER_HANDLER, protocolEncoder);

            // 设置解码器
            final ChannelInboundHandlerAdapter decoder = iotSocketServer.getMessageDecoder();
            if(decoder == null) {
                throw new ProtocolException("未指定设备报文解码器：" + serverComponent.getName());
            }
            p.addFirst(SERVER_DECODER_HANDLER, decoder);

            // 有一个值设定, 就启用
            final ConnectProperties config = iotSocketServer.config();
            if(config.getReaderIdleTime() > 0 || config.getAllIdleTime() > 0
                    || config.getWriterIdleTime() > 0) {
                p.addLast(IDLE_STATE_EVENT_HANDLER, new IdleStateHandler(config.getReaderIdleTime()
                        , config.getWriterIdleTime(), config.getAllIdleTime(), TimeUnit.SECONDS));
            }

            // 新增事件管理处理
            final EventManagerHandler instance = EventManagerHandler.getInstance(deviceManager, COMPONENT_FACTORY);
            if(p.get(IDLE_STATE_EVENT_HANDLER) != null) { // 如果有启用超时处理
                p.addAfter(IDLE_STATE_EVENT_HANDLER, EVENT_MANAGER_HANDLER, instance);
            } else {
                p.addLast(EVENT_MANAGER_HANDLER, instance);
            }

            // 最后设置业务处理器
            p.addLast(SERVER_SERVICE_HANDLER, protocolHandler);
        } else {
            logger.error("查无与端口: {}匹配的服务组件: {}, 所有与此端口连接的设备都无法处理", port, DeviceServerComponent.class.getSimpleName());
        }
    }

    protected void doBind(final ApplicationContext context){
        // 监听TCP端口
        COMPONENT_FACTORY.getServerComponents().forEach(item -> item.deviceServer().doBind(tcpBootstrap, context));

        // 监听UDP端口
        COMPONENT_FACTORY.getUdpServerComponents().forEach(item -> item.deviceServer().doBind(getUdpBootstrap(item), context));
    }

    private AbstractBootstrap getUdpBootstrap(UdpServerComponent serverComponent) {
        return new Bootstrap().group(workerGroup).channel(NioDatagramChannel.class)
                // 设置读缓冲区为2M
                .option(ChannelOption.SO_RCVBUF, 1024 * 1024)
                // 设置写缓冲区为1M
                .option(ChannelOption.SO_SNDBUF, 1024 * 1024)
                .option(EpollChannelOption.SO_REUSEPORT, true)
                .option(ChannelOption.SO_BROADCAST, true)
                .handler(new ChannelInitializer<NioDatagramChannel>() {
                    @Override
                    protected void initChannel(NioDatagramChannel ch) throws Exception {
                        IotSocketServer iotSocketServer = serverComponent.deviceServer();

                        serverComponent.init(ch.pipeline(), ch);

                        // 新增解码器到处理链第一个位置
                        final ChannelInboundHandlerAdapter decoder = iotSocketServer.getMessageDecoder();
                        if(decoder == null) {
                            throw new ProtocolException("未指定设备报文解码器：" + serverComponent.getName());
                        }
                        ch.pipeline().addFirst(SERVER_DECODER_HANDLER, decoder);

                        // 新增业务处理器到处理链到最后一个位置
                        ch.pipeline().addLast(SERVER_SERVICE_HANDLER, new ProtocolBusinessHandler(COMPONENT_FACTORY, BUSINESS_FACTORY));
                    }
                });
    }

    public static void publishApplicationEvent(ApplicationEvent event) {
        applicationContext.publishEvent(event);
    }

    public static <T> T getBean(Class<T> requiredClass) {
        return BEAN_FACTORY.getBean(requiredClass);
    }

    public static ServerComponent getServerComponent(Class<? extends SocketMessage> messageClass) {
        return COMPONENT_FACTORY.getByClass(messageClass);
    }

    public static ServerComponent getServerComponent(int port) {
        return COMPONENT_FACTORY.getByPort(port);
    }

    public static BusinessFactory getBusinessFactory() {
        return IotServeBootstrap.BUSINESS_FACTORY;
    }

    @Bean
    public ServerProtocolHandleFactory deviceRequestBusinessFactory() {
        return new ServerProtocolHandleFactory();
    }

    @Bean({"deviceManager", "devicePipelineManager"})
    @ConditionalOnMissingBean(name = {"devicePipelineManager", "deviceManager"})
    public DevicePipelineManager devicePipelineManager() {
        return DevicePipelineManager.getInstance();
    }

    @Bean
    public ProtocolBusinessHandler businessHandler(ServerComponentFactory componentFactory
            , ServerProtocolHandleFactory handleFactory) {
        return new ProtocolBusinessHandler(componentFactory, handleFactory);
    }

    /**
     * 服务组件工厂
     * @return
     */
    @Bean
    public ServerComponentFactory serverComponentFactory() {
        return new ServerComponentFactory();
    }

    /**
     * 设备协议编码器
     * 此编码器用于所有的设备
     * @see ChannelHandler.Sharable 单例处理器
     * @see SocketMessage#getMessage()
     * @param componentFactory
     * @return
     */
    @Bean
    public DeviceProtocolEncoder deviceProtocolEncoder(ServerComponentFactory componentFactory) {
        return new DeviceProtocolEncoder(componentFactory);
    }

    /**
     * 用于监听应用程序客户端链接的服务端组件, 默认启用
     * @return
     */
    @Bean
    @ConditionalOnExpression("${iot.server.proxy.start:true}")
    public ClientProxyServerComponent appServerComponent(IotServerProperties properties) {
        return new ClientProxyServerComponent(properties.getProxy());
    }

    @Bean
    @ConditionalOnBean(ClientProxyServerComponent.class)
    public ClientProxyServerHandle appClientServerHandle(ObjectProvider<ClientHandleFactory> handleFactories) {
        return new ClientProxyServerHandle(handleFactories);
    }

    @Bean
    @ConditionalOnBean(ClientProxyServerComponent.class)
    public ClientHandleBeanPostProcessor clientHandleFactory() {
        return new ClientHandleBeanPostProcessor();
    }

    /**
     * 设备服务端协议的超时管理器
     * @param componentFactory
     * @return
     */
    @Bean("serverTimeoutProtocolManager")
    @ConditionalOnMissingBean(name = "serverTimeoutProtocolManager")
    public ServerTimeoutProtocolManager serverTimeoutProtocolManager(ServerComponentFactory componentFactory) {
        List<ProtocolTimeoutStorage> storages = componentFactory.getServerComponents()
                .stream()
                .filter(item->item.protocolTimeoutStorage() != null)
                .map(item -> item.protocolTimeoutStorage())
                .collect(Collectors.toList());

        return new ServerTimeoutProtocolManager(storages);
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        IotServeBootstrap.BEAN_FACTORY = beanFactory;
    }

    public EventLoopGroup getWorkerGroup() {
        return workerGroup;
    }

    @Override
    public void destroy() throws Exception {
        try {
            if(bossGroup != null)
                bossGroup.shutdownGracefully();
            if(workerGroup != null)
                workerGroup.shutdownGracefully();

        } catch (Exception e) {
            logger.error("关闭应用时错误", e);
        }
    }
}
