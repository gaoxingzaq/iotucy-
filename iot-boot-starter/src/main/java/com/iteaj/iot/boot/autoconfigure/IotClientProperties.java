package com.iteaj.iot.boot.autoconfigure;

import com.iteaj.iot.client.ClientConnectProperties;
import com.iteaj.iot.client.proxy.ClientProxyProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "iot.client")
public class IotClientProperties {

    /**
     * 应用程序客户端代理配置
     */
    private ClientProxyConnectProperties proxy;

    public static class ClientProxyConnectProperties extends ClientProxyProperties {

    }

    public ClientProxyConnectProperties getProxy() {
        return proxy;
    }

    public void setProxy(ClientProxyConnectProperties proxy) {
        this.proxy = proxy;
    }

}
