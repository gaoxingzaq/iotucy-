package com.iteaj.iot.taos;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.iteaj.iot.taos.mybatis.MybatisPlusInnerAdapter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * create time: 2022/1/18
 *
 * @author iteaj
 * @since 1.0
 */
public class IotTaosAutoConfiguration {

    @ConditionalOnClass(name = {
            "com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor",
            "com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor"
    })
    @Configuration
    public static class MybatisPlusConfiguration {
        @Bean
        public MybatisPlusInnerAdapter mybatisPlusInnerAdapter(MybatisPlusInterceptor interceptor) {
            return new MybatisPlusInnerAdapter();
        }
    }


}
