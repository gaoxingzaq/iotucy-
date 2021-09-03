package com.iteaj.network.test;

import com.iteaj.network.config.ConnectProperties;
import com.iteaj.network.test.client.fixed.FixedLengthClientComponent;
import com.iteaj.network.test.client.line.LineClientComponent;
import com.iteaj.network.test.mqtt.MqttClientTestComponent;
import com.iteaj.network.test.server.fixed.TestFixedLengthDecoderComponent;
import com.iteaj.network.test.server.line.TestLineBasedFrameDecoderComponent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@EnableConfigurationProperties(IotTestProperties.class)
public class IotTestAutoConfiguration {

    @Autowired
    private IotTestProperties properties;

    @Bean
    @ConditionalOnExpression("${iot.test.line.port:null}!=null and ${iot.test.server:false} != false")
    public TestLineBasedFrameDecoderComponent lineBasedFrameDecoderComponent() {
        return new TestLineBasedFrameDecoderComponent(properties.getLine());
    }

    @Bean
    @ConditionalOnExpression("${iot.test.line.port:null}!=null")
    public LineClientComponent lineClientComponent() {
        IotTestProperties.TestConnectConfig line = properties.getLine();
        return new LineClientComponent(new ConnectProperties(line.getHost(), line.getPort()));
    }

    /**
     * 固定长度解码器服务端测试
     * @return
     */
    @Bean
    @ConditionalOnExpression("${iot.test.fixed.port:null}!=null and ${iot.test.server:false} != false")
    public TestFixedLengthDecoderComponent lengthClientComponent() {
        return new TestFixedLengthDecoderComponent(properties.getFixed());
    }

    /**
     * 固定长度解码器客户端测试
     * @return
     */
    @Bean
    @ConditionalOnExpression("${iot.test.fixed.port:null}!=null")
    public FixedLengthClientComponent fixedLengthClientComponent() {
        return new FixedLengthClientComponent(properties.getFixed());
    }

    /**
     * mqtt协议客户端测试组件
     * @return
     */
    @Bean
    @ConditionalOnExpression("${iot.test.mqtt.port:null}!=null")
    public MqttClientTestComponent mqttClientTestComponent() {
        return new MqttClientTestComponent(properties.getMqtt());
    }
}
