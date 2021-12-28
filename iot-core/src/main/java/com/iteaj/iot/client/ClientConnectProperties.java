package com.iteaj.iot.client;

import com.iteaj.iot.config.ConnectProperties;

/**
 * 客户端连接配置
 */
public class ClientConnectProperties extends ConnectProperties {

    /**
     * 断开重连时间周期(秒)
     * 用于客户端
     */
    private long reconnect = 60;

    public ClientConnectProperties() { }

    public ClientConnectProperties(Integer port) {
        super(port);
    }

    public ClientConnectProperties(String host, Integer port) {
        super(host, port);
    }

    public ClientConnectProperties(Integer port, long allIdleTime, long readerIdleTime, long writerIdleTime) {
        super(port, allIdleTime, readerIdleTime, writerIdleTime);
    }

    public ClientConnectProperties(String host, Integer port, long allIdleTime, long readerIdleTime, long writerIdleTime) {
        super(host, port, allIdleTime, readerIdleTime, writerIdleTime);
    }

    /**
     * 使用主机和端口号来标识客户端的唯一性
     * @see MultiClientManager
     * @return
     */
    public String connectKey() {
        return getHost() + ":" + getPort();
    }

    public long getReconnect() {
        return reconnect;
    }

    public void setReconnect(long reconnect) {
        this.reconnect = reconnect;
    }

    @Override
    public String toString() {
        return this.connectKey();
    }
}
