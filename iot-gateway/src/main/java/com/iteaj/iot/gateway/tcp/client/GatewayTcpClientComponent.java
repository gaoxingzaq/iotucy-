package com.iteaj.iot.gateway.tcp.client;

import com.iteaj.iot.AbstractProtocol;
import com.iteaj.iot.client.TcpSocketClient;
import com.iteaj.iot.client.component.TcpClientComponent;
import com.iteaj.iot.client.mqtt.MqttClient;
import com.iteaj.iot.config.ConnectProperties;
import com.iteaj.iot.gateway.GatewayProperties;
import io.netty.channel.nio.NioEventLoopGroup;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * create time: 2021/9/12
 *
 * @author iteaj
 * @since 1.0
 */
public class GatewayTcpClientComponent extends TcpClientComponent<GatewayTcpClientMessage> {

    private List<GatewayProperties.GatewayConnectProperties> properties;

    public GatewayTcpClientComponent(List<GatewayProperties.GatewayConnectProperties> properties) {
        super(null);
        this.properties = properties;
    }

    @Override
    public TcpSocketClient createNewClient(ConnectProperties config) {
        return new GatewayTcpClient(this, config);
    }
    @Override
    public void init(Object... args) {
        if(!CollectionUtils.isEmpty(properties)) {
            properties.forEach(item -> {
                if(item != null) {
                    TcpSocketClient newClient = createNewClient(item);
                    newClient.init((NioEventLoopGroup) args[0]);
                    newClient.connect(null, 3000);
                }
            });
        }
    }

    @Override
    public String getName() {
        return null;
    }

    @Override
    public String getDesc() {
        return null;
    }

    @Override
    public AbstractProtocol getProtocol(GatewayTcpClientMessage message) {
        return null;
    }

    @Override
    public void afterPropertiesSet() throws Exception { }
}
