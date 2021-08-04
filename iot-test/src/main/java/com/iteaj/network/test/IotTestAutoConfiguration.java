package com.iteaj.network.test;

import com.iteaj.network.test.server.line.TestLineBasedFrameDecoderComponent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

//@ConditionalOnExpression("${iot.test.client}")
@EnableConfigurationProperties(IotTestProperties.class)
public class IotTestAutoConfiguration {

    @Autowired
    private IotTestProperties properties;

    @Bean
    @ConditionalOnExpression("${iot.test.server}")
    public TestLineBasedFrameDecoderComponent lineBasedFrameDecoderComponentTest() {
        return new TestLineBasedFrameDecoderComponent(properties.getLine());
    }

}
