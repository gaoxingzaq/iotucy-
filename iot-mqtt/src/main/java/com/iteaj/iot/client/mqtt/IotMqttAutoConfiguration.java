package com.iteaj.iot.client.mqtt;

import com.iteaj.iot.client.mqtt.gateway.MqtGatewayPublishListener;
import com.iteaj.iot.client.mqtt.gateway.MqttGatewayComponent;
import com.iteaj.iot.client.mqtt.gateway.MqttGatewayHandle;
import com.iteaj.iot.client.mqtt.gateway.MqttGatewayProxyMatcher;
import com.iteaj.iot.client.mqtt.impl.DefaultMqttComponent;
import com.iteaj.iot.client.mqtt.impl.DefaultMqttConnectProperties;
import com.iteaj.iot.client.mqtt.impl.DefaultMqttSubscribeHandle;
import com.iteaj.iot.client.mqtt.impl.MqttSubscribeListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;

@EnableConfigurationProperties(DefaultMqttConnectProperties.class)
public class IotMqttAutoConfiguration {

    @Bean
    @ConditionalOnBean(MqttSubscribeListener.class)
    public DefaultMqttComponent defaultMqttComponent(DefaultMqttConnectProperties properties) {
        return new DefaultMqttComponent(properties);
    }

    @Bean
    @ConditionalOnBean(MqttSubscribeListener.class)
    @ConditionalOnMissingBean(DefaultMqttSubscribeHandle.class)
    public DefaultMqttSubscribeHandle defaultMqttSubscribeHandle() {
        return new DefaultMqttSubscribeHandle();
    }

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
