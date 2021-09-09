package com.iteaj.iot.test;

import com.iteaj.iot.client.mqtt.MqttConnectProperties;
import com.iteaj.iot.config.ConnectProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "iot.test")
public class IotTestProperties {

    /**
     * 启用客户端测试
     */
    private boolean client;

    /**
     * 启用服务端测试
     */
    private boolean server;

    /**
     * 基于换行符解码组件测试
     */
    private TestConnectConfig line;

    /**
     * 基于固定长度解码器测试
     */
    private TestConnectConfig fixed;

    /**
     * mqtt协议测试
     */
    private TestMqttConnectProperties mqtt;

    /**
     * Modbus Tcp 协议测试
     */
    private TestConnectConfig modbus;

    /**
     * 服务端主机地址
     */
    private String host = "127.0.0.1";

    public boolean isClient() {
        return client;
    }

    public void setClient(boolean client) {
        this.client = client;
    }

    public boolean isServer() {
        return server;
    }

    public void setServer(boolean server) {
        this.server = server;
    }

    public TestConnectConfig getLine() {
        return line;
    }

    public void setLine(TestConnectConfig line) {
        this.line = line;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public static class TestConnectConfig extends ConnectProperties {

        public TestConnectConfig() { }

        public TestConnectConfig(Integer port) {
            super(port);
        }

        public TestConnectConfig(String host, Integer port) {
            super(host, port);
        }

        /**
         * 测试的客户端数量
         */
        private int num;

        public int getNum() {
            return num;
        }

        public void setNum(int num) {
            this.num = num;
        }
    }

    public static class TestMqttConnectProperties extends MqttConnectProperties {
        /**
         * 测试的客户端数量
         */
        private int num;

        public int getNum() {
            return num;
        }

        public void setNum(int num) {
            this.num = num;
        }
    }

    public TestConnectConfig getFixed() {
        return fixed;
    }

    public void setFixed(TestConnectConfig fixed) {
        this.fixed = fixed;
    }

    public TestMqttConnectProperties getMqtt() {
        return mqtt;
    }

    public void setMqtt(TestMqttConnectProperties mqtt) {
        this.mqtt = mqtt;
    }

    public TestConnectConfig getModbus() {
        return modbus;
    }

    public void setModbus(TestConnectConfig modbus) {
        this.modbus = modbus;
    }
}
