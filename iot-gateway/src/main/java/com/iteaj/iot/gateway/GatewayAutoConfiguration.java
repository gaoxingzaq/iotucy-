package com.iteaj.iot.gateway;

import com.iteaj.iot.FrameworkComponent;
import com.iteaj.iot.client.IotClientBootstrap;
import com.iteaj.iot.gateway.mqtt.MqttGatewayComponent;
import com.iteaj.iot.gateway.mqtt.MqttGatewayHandler;
import com.iteaj.iot.gateway.mqtt.client.GatewayMqttClientComponent;
import com.iteaj.iot.gateway.server.GatewayComponent;
import com.iteaj.iot.gateway.tcp.DefaultGatewayHandler;
import com.iteaj.iot.gateway.tcp.client.GatewayTcpClientComponent;
import io.netty.channel.ChannelPipeline;
import org.aopalliance.intercept.MethodInterceptor;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Method;

/**
 * create time: 2021/9/12
 *
 * @author iteaj
 * @since 1.0
 */
@AutoConfigureAfter(IotClientBootstrap.class)
@EnableConfigurationProperties(GatewayProperties.class)
public class GatewayAutoConfiguration implements BeanFactoryPostProcessor {

    @Bean
    @ConditionalOnExpression("${iot.gateway.proxy:false}==true")
    public GatewayMqttClientComponent gatewayMqttClientComponent(GatewayProperties properties) {
        return new GatewayMqttClientComponent(properties.getMqtt());
    }

    @Bean
    @ConditionalOnExpression("${iot.gateway.proxy:false}==true")
    public GatewayTcpClientComponent gatewayTcpClientComponent(GatewayProperties properties) {
        return new GatewayTcpClientComponent(properties.getTcp());
    }

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        beanFactory.addBeanPostProcessor(new BeanPostProcessor() {

            private Method init;

            {
                try {
                    init = FrameworkComponent.class.getMethod("init", Object[].class);
                } catch (NoSuchMethodException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
                if(bean instanceof GatewayComponent) {
                    ProxyFactory proxyFactory = new ProxyFactory();
                    proxyFactory.setTarget(bean);
                    proxyFactory.setProxyTargetClass(true);

                    proxyFactory.addAdvice((MethodInterceptor) methodInvocation -> {
                        ReflectionUtils.makeAccessible(methodInvocation.getMethod());

                        /**
                         * @see FrameworkComponent#init(Object...) 对此方法进行代理, 新增网关处理器
                         */
                        if(methodInvocation.getMethod().getName().equals(init.getName())) {
                            Object[] argument = (Object[]) methodInvocation.getArguments()[0];
                            ChannelPipeline pipeline = (ChannelPipeline) argument[0];
                            // mqtt网关处理器
                            if(bean instanceof MqttGatewayComponent) {
                                pipeline.addLast(GatewayConsts.GATEWAY_HANDLER, MqttGatewayHandler.INSTANCE);

                                // 默认Tcp网关处理器
                            } else {
                                pipeline.addLast(GatewayConsts.GATEWAY_HANDLER, DefaultGatewayHandler.INSTANCE);
                            }
                        }

                        return ReflectionUtils.invokeMethod(methodInvocation.getMethod(), methodInvocation.getThis(), methodInvocation.getArguments());
                    });

                    // 对网关组件进行代理, 新增对应的Handler
                    return proxyFactory.getProxy();
                }

                return bean;
            }
        });
    }
}
