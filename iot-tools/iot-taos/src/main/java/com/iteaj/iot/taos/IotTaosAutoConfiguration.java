package com.iteaj.iot.taos;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;

import javax.sql.DataSource;

/**
 * create time: 2022/1/18
 *
 * @author iteaj
 * @since 1.0
 */
@Configuration
@EnableScheduling
public class IotTaosAutoConfiguration implements BeanFactoryPostProcessor {

    @Configuration
    @AutoConfigureAfter(DataSourceAutoConfiguration.class)
    public static class DataSourceConfiguration {

        @Bean
        @ConditionalOnMissingBean(name = "jdbcTemplate")
        public JdbcTemplate jdbcTemplate(DataSource dataSource) {
            return new JdbcTemplate(dataSource);
        }
    }

    @Bean
    @ConditionalOnMissingBean(TaosSqlManager.class)
    public TaosSqlManager taosSqlManager() {
        return new DefaultTaosSqlManager();
    }

    @Bean
    @ConditionalOnMissingBean(TaosSqlContextScheduler.class)
    public TaosSqlContextScheduler taosSqlContextScheduler() {
        return new DefaultSqlContextScheduler();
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
