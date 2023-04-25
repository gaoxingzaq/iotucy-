package com.iteaj.iot.server;

import com.iteaj.iot.*;
import com.iteaj.iot.business.BusinessFactory;
import com.iteaj.iot.client.ClientHandleFactory;
import com.iteaj.iot.client.ClientProxyServerComponent;
import com.iteaj.iot.client.ClientProxyServerHandle;
import com.iteaj.iot.client.handle.ClientHandleBeanPostProcessor;
import com.iteaj.iot.codec.adapter.SocketMessageDecoderDelegation;
import com.iteaj.iot.config.ConnectProperties;
import com.iteaj.iot.server.codec.DeviceProtocolEncoder;
import com.iteaj.iot.server.codec.UdpServerProtocolEncoder;
import com.iteaj.iot.server.endpoints.ServerHealthWebsocketEndpoint;
import com.iteaj.iot.server.handle.EventManagerHandler;
import com.iteaj.iot.server.handle.ProtocolBusinessHandler;
import com.iteaj.iot.server.udp.UdpServerComponent;
import com.iteaj.iot.server.udp.impl.DefaultUdpConnectProperties;
import com.iteaj.iot.server.udp.impl.DefaultUdpServerComponent;
import com.iteaj.iot.server.websocket.impl.DefaultWebSocketServerComponent;
import com.iteaj.iot.server.websocket.impl.DefaultWebSocketServerProtocolHandle;
import io.netty.bootstrap.AbstractBootstrap;
import io.netty.bootstrap.Bootstrap;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioDatagramChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.timeout.IdleStateHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.iteaj.iot.CoreConst.*;

/**
 * Create Date By 2021-09-06
 *  <h4>设备网络通信程序启动入口</h4>
 * @author teaj
 * @since 1.7
 */
@Order(88158)
@AutoConfigureAfter(IotCoreConfiguration.class)
@EnableConfigurationProperties({IotServerProperties.class, DefaultUdpConnectProperties.class})
public class IotServeBootstrap implements InitializingBean, BeanFactoryAware, ApplicationRunner {

    private final IotCoreProperties coreProperties;
    public static BeanFactory BEAN_FACTORY; //spring bean factory

    private ServerBootstrap tcpBootstrap;
    private IotThreadManager threadManager;
    public DeviceProtocolEncoder protocolEncoder;
    private ProtocolBusinessHandler protocolHandler;
    private UdpServerProtocolEncoder udpProtocolEncoder;


    protected static ApplicationContext applicationContext;
    public static ServerComponentFactory COMPONENT_FACTORY;
    public static ServerProtocolHandleFactory BUSINESS_FACTORY;
    private ServerTimeoutProtocolManager serverTimeoutProtocolManager;
    @Autowired
    private ServerBootstrapInitializing serverBootstrapInitializing;

    private static Logger logger = LoggerFactory.getLogger(IotServeBootstrap.class);

    public IotServeBootstrap(ApplicationContext applicationContext, IotThreadManager threadManager, IotCoreProperties coreProperties) {
        this.threadManager = threadManager;
        this.coreProperties = coreProperties;
        this.applicationContext = applicationContext;
    }

    @Override
    public void afterPropertiesSet() throws Exception { }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        try {
            if(null == BUSINESS_FACTORY) {
                throw new IllegalArgumentException("找不到业务工厂：" + ServerProtocolHandleFactory.class.getName());
            }

            // 启动所有组件
            ServerComponentFactory.getInstance().start(null);

            // 启用超时管理器
            this.serverTimeoutProtocolManager.start(null);

            // 初始化Netty服务
            initNettyServer();

            // 开启端口监听
            doBind(applicationContext);

            logger.info("IOT服务端应用启动成功 启用组件数：{}", ServerComponentFactory.getInstance().size());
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
        // 初始化tcp服务
        final List<TcpServerComponent> serverComponents =
                ServerComponentFactory.getInstance().getTcpserverComponents();

        if(!CollectionUtils.isEmpty(serverComponents)) {
            initTcpServe();

            // 所有组件初始化完成
            serverComponents.forEach(item -> item.finished());
        }

        return this;
    }

    protected void initTcpServe() {
        IotThreadManager threadManager = IotThreadManager.instance();
        tcpBootstrap = new ServerBootstrap().group(threadManager.getBossGroup(), threadManager.getWorkerGroup())
                .handler(new LoggingHandler(coreProperties.getLevel()));
        this.serverBootstrapInitializing.tcp(tcpBootstrap);
        tcpBootstrap.channel(NioServerSocketChannel.class)
                .childHandler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    public void initChannel(SocketChannel ch) throws Exception {
                        ChannelPipeline p = ch.pipeline();

                        int port = ch.parent().localAddress().getPort();
                        IotServeBootstrap.this.doSocketChannelInitializer(ch, p, port);
                    }
                });

    }

    protected void doSocketChannelInitializer(SocketChannel ch, ChannelPipeline p, int port) {
        SocketServerComponent serverComponent = COMPONENT_FACTORY.getByPort(port);
        if(serverComponent instanceof TcpServerComponent) {
            if(serverComponent instanceof BeanFactoryAware) {
                ((BeanFactoryAware) serverComponent).setBeanFactory(BEAN_FACTORY);
            }

            // 设置编码器
            p.addFirst(SERVER_ENCODER_HANDLER, protocolEncoder);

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
            final EventManagerHandler instance = EventManagerHandler.getInstance(COMPONENT_FACTORY);
            if(p.get(IDLE_STATE_EVENT_HANDLER) != null) { // 如果有启用超时处理
                p.addAfter(IDLE_STATE_EVENT_HANDLER, EVENT_MANAGER_HANDLER, instance);
            } else {
                p.addLast(EVENT_MANAGER_HANDLER, instance);
            }

            // 最后设置业务处理器
            p.addLast(SERVER_SERVICE_HANDLER, protocolHandler);

            // 自定义处理器
            serverComponent.doInitChannel(p);
        } else {
            logger.error("查无与端口: {}匹配的服务组件: {}, 所有与此端口连接的设备都无法处理", port, TcpServerComponent.class.getSimpleName());
        }
    }

    protected void doBind(final ApplicationContext context){
        // 监听TCP端口
        ServerComponentFactory.getInstance().getTcpserverComponents()
                .forEach(item -> item.doBind(tcpBootstrap, context));

        // 监听UDP端口
        ServerComponentFactory.getInstance().getUdpServerComponents()
                .forEach(item -> item.doBind(getUdpBootstrap(item), context));
    }

    private AbstractBootstrap getUdpBootstrap(UdpServerComponent serverComponent) {
        Bootstrap handler = new Bootstrap()
                .group(IotThreadManager.instance().getWorkerGroup())
                .channel(NioDatagramChannel.class);
        this.serverBootstrapInitializing.udp(handler);
        return handler.handler(new ChannelInitializer<NioDatagramChannel>() {
            @Override
            protected void initChannel(NioDatagramChannel ch) throws Exception {
                // 设置编码器
                ch.pipeline().addFirst(SERVER_ENCODER_HANDLER, udpProtocolEncoder);

                // 新增解码器到处理链第一个位置
                final ChannelInboundHandlerAdapter decoder = serverComponent.getMessageDecoder();
                if (decoder == null) {
                    throw new ProtocolException("未指定设备报文解码器：" + serverComponent.getName());
                }

                serverComponent.setChannel(ch);

                if(decoder instanceof SocketMessageDecoderDelegation) {
                    if(((SocketMessageDecoderDelegation<?>) decoder).getDelegation() == null) {
                        ((SocketMessageDecoderDelegation<?>) decoder).setDelegation(serverComponent);
                    }
                }

                ch.pipeline().addFirst(SERVER_DECODER_HANDLER, decoder);

                // 新增业务处理器到处理链到最后一个位置
                ch.pipeline().addLast(SERVER_SERVICE_HANDLER, new ProtocolBusinessHandler(COMPONENT_FACTORY, BUSINESS_FACTORY));

                // 自定义处理器
                serverComponent.doInitChannel(ch.pipeline());
            }
        });
    }

    public static void publishApplicationEvent(ApplicationEvent event) {
        applicationContext.publishEvent(event);
    }

    public static <T> T getBean(Class<T> requiredClass) {
        return BEAN_FACTORY.getBean(requiredClass);
    }

    public static SocketServerComponent getServerComponent(Class<? extends SocketMessage> messageClass) {
        return COMPONENT_FACTORY.getByClass(messageClass);
    }

    public static SocketServerComponent getServerComponent(int port) {
        return COMPONENT_FACTORY.getByPort(port);
    }

    public static BusinessFactory getBusinessFactory() {
        return IotServeBootstrap.BUSINESS_FACTORY;
    }

    @Bean
    public ServerProtocolHandleFactory deviceRequestBusinessFactory() {
        return BUSINESS_FACTORY = new ServerProtocolHandleFactory();
    }

    @Bean
    public ProtocolBusinessHandler businessHandler(ServerComponentFactory componentFactory
            , ServerProtocolHandleFactory handleFactory) {
        return this.protocolHandler = new ProtocolBusinessHandler(componentFactory, handleFactory);
    }

    /**
     * 服务组件工厂
     * @return
     */
    @Bean
    public ServerComponentFactory serverComponentFactory(ObjectProvider<SocketServerComponent> provider) {
        COMPONENT_FACTORY = ServerComponentFactory.getInstance();
        provider.forEach(item -> COMPONENT_FACTORY.register(item));
        return COMPONENT_FACTORY;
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
        return this.protocolEncoder = new DeviceProtocolEncoder(componentFactory);
    }

    /**
     * udp协议使用的编码器
     * @param componentFactory
     * @return
     */
    @Bean
    public UdpServerProtocolEncoder udpProtocolEncoder(ServerComponentFactory componentFactory) {
        return this.udpProtocolEncoder = new UdpServerProtocolEncoder(componentFactory);
    }

    @Bean
    @ConditionalOnProperty(prefix = "iot.server.udp.default", name = "start", havingValue = "true")
    public DefaultUdpServerComponent defaultUdpServerComponent(DefaultUdpConnectProperties properties) {
        return new DefaultUdpServerComponent(properties);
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

    @Bean
    @ConditionalOnMissingBean(ServerBootstrapInitializing.class)
    public ServerBootstrapInitializing serverBootstrapInitializing() {
        return new DefaultServerBootstrapInitializing();
    }

    /**
     * 设备服务端协议的超时管理器
     * @param componentFactory
     * @return
     */
    @Bean("serverTimeoutProtocolManager")
    @ConditionalOnMissingBean(name = "serverTimeoutProtocolManager")
    public ServerTimeoutProtocolManager serverTimeoutProtocolManager(ServerProtocolHandleFactory handleFactory
            , ServerComponentFactory componentFactory) {
        List<ProtocolTimeoutStorage> storages = componentFactory.getTcpserverComponents()
                .stream()
                .filter(item->item.protocolTimeoutStorage() != null)
                .map(item -> item.protocolTimeoutStorage())
                .collect(Collectors.toList());

        return this.serverTimeoutProtocolManager = new ServerTimeoutProtocolManager(handleFactory, storages);
    }

    @Bean
    @ConditionalOnProperty(prefix = "iot.server", name = "websocket.start", havingValue = "true")
    public DefaultWebSocketServerComponent defaultWebSocketServerComponent(IotServerProperties properties) {
        return new DefaultWebSocketServerComponent(properties.getWebsocket());
    }

    @Bean
    @ConditionalOnBean(DefaultWebSocketServerComponent.class)
    public DefaultWebSocketServerProtocolHandle defaultWebSocketProtocolHandle() {
        return new DefaultWebSocketServerProtocolHandle();
    }

    @Bean
    @ConditionalOnBean(DefaultWebSocketServerComponent.class)
    public ServerHealthWebsocketEndpoint serverHealthWebsocketEndpoint(ServerComponentFactory factory) {
        return new ServerHealthWebsocketEndpoint(factory);
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        IotServeBootstrap.BEAN_FACTORY = beanFactory;
    }


}
