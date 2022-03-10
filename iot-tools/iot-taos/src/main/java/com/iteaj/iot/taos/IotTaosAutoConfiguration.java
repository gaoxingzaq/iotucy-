package com.iteaj.iot.taos;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * create time: 2022/1/18
 *
 * @author iteaj
 * @since 1.0
 */
@Configuration
public class IotTaosAutoConfiguration implements BeanFactoryPostProcessor {

    @Bean
    @ConditionalOnMissingBean(TaosSqlManager.class)
    public TaosSqlManager taosSqlManager() {
        return new DefaultTaosSqlManager();
    }

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        final TaosHandleProxyFactory proxyFactory = new TaosHandleProxyFactory(beanFactory);
        beanFactory.addBeanPostProcessor(new BeanPostProcessor() {

            @Override
            public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
                if(bean instanceof TaosHandle) {
                    return proxyFactory.createProxy((TaosHandle) bean);
                }

                return BeanPostProcessor.super.postProcessAfterInitialization(bean, beanName);
            }
        });
    }
}
