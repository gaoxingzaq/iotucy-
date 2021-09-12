package com.iteaj.iot.gateway;

import com.iteaj.iot.client.mqtt.MqttConnectProperties;
import com.iteaj.iot.config.ConnectProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * create time: 2021/9/12
 *  iot框架网关模块配置信息
 * @author iteaj
 * @since 1.0
 */
@ConfigurationProperties(prefix = "iot.gateway")
public class GatewayProperties {

    /**
     * tcp服务器配置(支持负载均衡)
     */
    private List<GatewayConnectProperties> tcp;

    /**
     * mqtt broker配置(支持负载均衡)
     */
    private List<GatewayMqttConnectProperties> mqtt;

    public static class GatewayConnectProperties extends ConnectProperties {

        /**
         * 权重
         */
        private int weight = 0;

        public int getWeight() {
            return weight;
        }

        public GatewayConnectProperties setWeight(int weight) {
            this.weight = weight;
            return this;
        }
    }

    public static class GatewayMqttConnectProperties extends MqttConnectProperties {

        /**
         * 权重
         */
        private int weight = 0;

        public int getWeight() {
            return weight;
        }

        public GatewayMqttConnectProperties setWeight(int weight) {
            this.weight = weight;
            return this;
        }
    }

    public List<GatewayConnectProperties> getTcp() {
        return tcp;
    }

    public GatewayProperties setTcp(List<GatewayConnectProperties> tcp) {
        this.tcp = tcp;
        return this;
    }

    public List<GatewayMqttConnectProperties> getMqtt() {
        return mqtt;
    }

    public GatewayProperties setMqtt(List<GatewayMqttConnectProperties> mqtt) {
        this.mqtt = mqtt;
        return this;
    }
}
