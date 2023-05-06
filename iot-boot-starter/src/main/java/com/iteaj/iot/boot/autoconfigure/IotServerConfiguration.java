package com.iteaj.iot.boot.autoconfigure;

import com.iteaj.iot.ComponentFactory;
import com.iteaj.iot.ProtocolTimeoutStorage;
import com.iteaj.iot.boot.ClientHandleBeanPostProcessor;
import com.iteaj.iot.boot.condition.ConditionalOnIotServer;
import com.iteaj.iot.boot.core.IotCoreConfiguration;
import com.iteaj.iot.business.ProtocolHandleFactory;
import com.iteaj.iot.client.ClientHandleFactory;
import com.iteaj.iot.client.ClientProxyServerComponent;
import com.iteaj.iot.client.ClientProxyServerHandle;
import com.iteaj.iot.server.DefaultServerBootstrapInitializing;
import com.iteaj.iot.server.ServerBootstrapInitializing;
import com.iteaj.iot.server.ServerTimeoutProtocolManager;
import com.iteaj.iot.server.SocketServerComponent;
import com.iteaj.iot.server.endpoints.ServerHealthWebsocketEndpoint;
import com.iteaj.iot.server.udp.impl.DefaultUdpServerComponent;
import com.iteaj.iot.server.websocket.WebSocketServerListener;
import com.iteaj.iot.server.websocket.impl.DefaultWebSocketServerComponent;
import com.iteaj.iot.server.websocket.impl.DefaultWebSocketServerProtocolHandle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.*;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Create Date By 2021-09-06
 *  <h4>设备网络通信程序启动入口</h4>
 * @author teaj
 * @since 1.7
 */
@Order(88158)
@ConditionalOnIotServer
@AutoConfigureAfter(IotCoreConfiguration.class)
@EnableConfigurationProperties({IotServerProperties.class})
public class IotServerConfiguration implements InitializingBean, BeanFactoryAware {

    public static BeanFactory BEAN_FACTORY; //spring bean factory

    protected static ApplicationContext applicationContext;
    public final ComponentFactory componentFactory;
    public final ProtocolHandleFactory protocolHandleFactory;
    private ServerTimeoutProtocolManager serverTimeoutProtocolManager;

    private static Logger logger = LoggerFactory.getLogger(IotServerConfiguration.class);

    public IotServerConfiguration(ApplicationContext applicationContext
            , ComponentFactory componentFactory
            , ProtocolHandleFactory protocolHandleFactory) {
        this.applicationContext = applicationContext;
        this.componentFactory = componentFactory;
        this.protocolHandleFactory = protocolHandleFactory;
    }

    @Override
    public void afterPropertiesSet() throws Exception { }

    @Bean
    @ConditionalOnProperty(prefix = "iot.server.udp", name = "start", havingValue = "true")
    public DefaultUdpServerComponent defaultUdpServerComponent(IotServerProperties properties) {
        return new DefaultUdpServerComponent(properties.getUdp());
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
        return new ClientProxyServerHandle(handleFactories.getIfAvailable());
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
    public ServerTimeoutProtocolManager serverTimeoutProtocolManager(ProtocolHandleFactory handleFactory, ComponentFactory componentFactory) {
        List<ProtocolTimeoutStorage> storages = componentFactory.servers()
                .stream()
                .filter(item-> item instanceof SocketServerComponent)
                .map(item -> (SocketServerComponent) item)
                .filter(item -> item.protocolTimeoutStorage() != null)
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
    public DefaultWebSocketServerProtocolHandle defaultWebSocketProtocolHandle(ObjectProvider<WebSocketServerListener> listeners) {
        Map<String, WebSocketServerListener> listenerMap = new HashMap<>();
        listeners.forEach(item -> {
            WebSocketServerListener listener = listenerMap.get(item.uri());
            if(listener != null) {
                // 监听器不支持一对多
                throw new BeanInitializationException("此uri["+item.uri()+"]已经配置WebSocket监听器["+listener.getClass().getSimpleName()+"]");
            }

            listenerMap.put(item.uri(), item);
        });

        if(listenerMap.size() == 0) {
            this.logger.warn("WebSocket默认组件未指定任何监听器["+ WebSocketServerListener.class.getSimpleName()+"], 这将导致没办法处理任何客户端请求");
        }
        return new DefaultWebSocketServerProtocolHandle(listenerMap);
    }

    @Bean
    @ConditionalOnBean(DefaultWebSocketServerComponent.class)
    public ServerHealthWebsocketEndpoint serverHealthWebsocketEndpoint() {
        return new ServerHealthWebsocketEndpoint(applicationContext.getStartupDate());
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        IotServerConfiguration.BEAN_FACTORY = beanFactory;
    }


}
