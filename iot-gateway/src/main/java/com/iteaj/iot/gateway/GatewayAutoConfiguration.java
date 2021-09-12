package com.iteaj.iot.gateway;

import com.iteaj.iot.FrameworkComponent;
import com.iteaj.iot.client.IotClientBootstrap;
import com.iteaj.iot.gateway.server.GatewayComponent;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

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
//                    return ProxyFactory.getProxy(GatewayComponent.class, (MethodInterceptor) invocation -> {
//                        return invocation.getMethod().invoke(invocation.getThis(), invocation.getArguments());
//                    });
                }

                return bean;
            }
        });
    }
}
