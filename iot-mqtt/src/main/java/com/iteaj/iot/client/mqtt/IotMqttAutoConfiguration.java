package com.iteaj.iot.client.mqtt;

import com.iteaj.iot.client.mqtt.gateway.MqtGatewayPublishListener;
import com.iteaj.iot.client.mqtt.gateway.MqttGatewayComponent;
import com.iteaj.iot.client.mqtt.gateway.MqttGatewayHandle;
import com.iteaj.iot.client.mqtt.gateway.MqttGatewayProxyMatcher;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;

public class IotMqttAutoConfiguration {

    @Bean
    @ConditionalOnBean(MqttGatewayHandle.class)
    public MqttGatewayComponent mqttGatewayComponent() {
        return (MqttGatewayComponent) new MqttGatewayComponent().setPublishListener(new MqtGatewayPublishListener());
    }

    @Bean
    @Order(10000)
    @ConditionalOnBean(MqttGatewayHandle.class)
    @ConditionalOnMissingBean(MqttGatewayProxyMatcher.class)
    public MqttGatewayProxyMatcher mqttGatewayProxyMatcher() {
        return new MqttGatewayProxyMatcher();
    }
}
