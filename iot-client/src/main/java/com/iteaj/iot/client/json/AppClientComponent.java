package com.iteaj.iot.client.json;

import com.iteaj.iot.client.ClientProperties;
import com.iteaj.iot.client.TcpClientComponent;
import com.iteaj.iot.client.TcpSocketClient;
import com.iteaj.network.ProtocolFactory;
import com.iteaj.network.client.ClientMessage;
import com.iteaj.network.client.app.AppClientMessage;
import org.springframework.beans.factory.annotation.Autowired;

public class AppClientComponent extends TcpClientComponent {

    @Autowired
    private ClientProperties properties;

    @Override
    protected TcpSocketClient createClient() {
        ClientProperties.AppClient app = properties.getApp();
        return new IotAppClient(app.getHost(), app.getPort(), this);
    }

    @Override
    protected ProtocolFactory createProtocolFactory() {
        return new AppClientFactory();
    }

    @Override
    public String getName() {
        return "应用Tcp客户端";
    }

    @Override
    public String getDesc() {
        return "应用Tcp客户端 -> Tcp服务端 -> 设备等第三方客户端";
    }

    @Override
    public Class<? extends ClientMessage> messageClass() {
        return AppClientMessage.class;
    }
}
