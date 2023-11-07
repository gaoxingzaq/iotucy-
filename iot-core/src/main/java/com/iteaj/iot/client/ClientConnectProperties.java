package com.iteaj.iot.client;

import cn.hutool.core.util.StrUtil;
import com.iteaj.iot.config.ConnectProperties;

import java.net.InetSocketAddress;
import java.net.SocketAddress;

/**
 * 客户端连接配置
 */
public class ClientConnectProperties extends ConnectProperties {

    /**
     * 断开重连时间周期(秒)
     * 重试5次, 每次在次基础上递增
     */
    private long reconnect = 15;

    /**
     * 客户端唯一标识key
     * @see MultiClientManager#getClient(Object)
     */
    private String connectKey;

    /**
     * 本地主机地址
     * @see #getHost() 远程服务器主机
     */
    private String localHost;

    /**
     * 本地主机端口
     * @see #getPort() 远程服务器端口
     */
    private Integer localPort;

    /**
     * 客户都安连接超时时间(毫秒)
     */
    private long connectTimeout;

    public ClientConnectProperties() { }

    public ClientConnectProperties(Integer remotePort) {
        this("127.0.0.1", remotePort);
    }

    public ClientConnectProperties(String remoteHost, Integer remotePort) {
        this(remoteHost, remotePort, (Integer) null);
    }

    public ClientConnectProperties(String remoteHost, Integer remotePort, String connectKey) {
        this(remoteHost, remotePort, null, null, connectKey);
    }

    public ClientConnectProperties(String remoteHost, Integer remotePort, Integer localPort) {
        this(remoteHost, remotePort, null, localPort);
    }

    public ClientConnectProperties(String remoteHost, Integer remotePort, String localHost, Integer localPort) {
        this(remoteHost, remotePort, localHost, localPort, remoteHost + ":" + remotePort);
    }

    public ClientConnectProperties(String remoteHost, Integer remotePort, String localHost, Integer localPort, String connectKey) {
        super(remoteHost, remotePort);
        this.localHost = localHost;
        this.localPort = localPort;
        this.connectKey = connectKey;
        // 连接超时时间默认3秒
        this.connectTimeout = 3_000;
    }

    public SocketAddress remoteSocketAddress() {
        return new InetSocketAddress(this.getHost(), this.getPort());
    }

    public SocketAddress localSocketAddress() {
        if(this.getLocalHost() == null && this.getLocalPort() == null) {
            return null;
        } else if(StrUtil.isNotBlank(this.getLocalHost()) && this.getLocalPort() != null) {
            return new InetSocketAddress(this.getLocalHost(), this.getLocalPort());
        } else if(this.getLocalPort() != null) {
            return new InetSocketAddress(this.getLocalPort());
        } else if(this.getLocalHost() != null){
            return new InetSocketAddress(this.getLocalHost(), 0);
        } else {
            return null;
        }
    }

    /**
     * 使用主机和端口号来标识客户端的唯一性
     * @see MultiClientManager
     * @return
     */
    public String connectKey() {
        if(connectKey == null) {
            return getHost() + ":" + getPort();
        }

        return connectKey;
    }

    protected String getConnectKey() {
        return connectKey;
    }

    public ClientConnectProperties setConnectKey(String connectKey) {
        this.connectKey = connectKey;
        return this;
    }

    public long getReconnect() {
        return reconnect;
    }

    public void setReconnect(long reconnect) {
        this.reconnect = reconnect;
    }

    public String getLocalHost() {
        return localHost;
    }

    public void setLocalHost(String localHost) {
        this.localHost = localHost;
    }

    public Integer getLocalPort() {
        return localPort;
    }

    public void setLocalPort(Integer localPort) {
        this.localPort = localPort;
    }

    public long getConnectTimeout() {
        return connectTimeout;
    }

    public ClientConnectProperties setConnectTimeout(long connectTimeout) {
        this.connectTimeout = connectTimeout; return this;
    }

    @Override
    public String toString() {
        return this.connectKey();
    }
}
