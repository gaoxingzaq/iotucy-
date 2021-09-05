package com.iteaj.iot.client;

import com.iteaj.iot.config.ConnectProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "iot.client")
public class ClientProperties {

    /**
     * netty 线程组数量
     */
    private short threadNum = 3;

    /**
     * 应用程序客户端代理配置
     */
    private ClientProxy proxy;

    public static class ClientProxy extends ConnectProperties {

        /**
         * 心跳周期(秒)
         */
        private int heart = 60;

        /**
         * 代理客户端编号(默认uuid)
         */
        private String deviceSn;

        /**
         * 报文最大长度
         */
        private int maxFrameLength = 1024 * 1024;

        public int getHeart() {
            return heart;
        }

        public void setHeart(int heart) {
            this.heart = heart;
        }

        public String getDeviceSn() {
            return deviceSn;
        }

        public void setDeviceSn(String deviceSn) {
            this.deviceSn = deviceSn;
        }

        public int getMaxFrameLength() {
            return maxFrameLength;
        }

        public void setMaxFrameLength(int maxFrameLength) {
            this.maxFrameLength = maxFrameLength;
        }
    }

    public ClientProxy getProxy() {
        return proxy;
    }

    public void setProxy(ClientProxy proxy) {
        this.proxy = proxy;
    }

    public short getThreadNum() {
        return threadNum;
    }

    public void setThreadNum(short threadNum) {
        this.threadNum = threadNum;
    }
}
