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
     * 是否是反向代理服务器(提供代理服务)
     */
    private boolean proxy;

    /**
     * 是否是目标服务器(代理目标服务)
     */
    private boolean target;

    /**
     * Tcp最大帧长度(默认：1024)
     */
    private int maxFrameLength = 1024;

    /**
     * tcp代理目标服务器配置(支持负载均衡)
     */
    private List<GatewayConnectProperties> tcp;

    /**
     * mqtt broker代理目标服务器配置(支持负载均衡)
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

    public boolean isProxy() {
        return proxy;
    }

    public void setProxy(boolean proxy) {
        this.proxy = proxy;
    }

    public boolean isTarget() {
        return target;
    }

    public void setTarget(boolean target) {
        this.target = target;
    }

    public int getMaxFrameLength() {
        return maxFrameLength;
    }

    public void setMaxFrameLength(int maxFrameLength) {
        this.maxFrameLength = maxFrameLength;
    }
}
