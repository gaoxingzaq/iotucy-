package com.iteaj.iot.gateway.mqtt.client;

import com.iteaj.iot.AbstractProtocol;
import com.iteaj.iot.client.mqtt.MqttClient;
import com.iteaj.iot.client.mqtt.MqttClientComponent;
import com.iteaj.iot.client.mqtt.MqttConnectProperties;
import com.iteaj.iot.gateway.GatewayProperties;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.handler.codec.mqtt.MqttMessageBuilders;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * create time: 2021/9/12
 *
 * @author iteaj
 * @since 1.0
 */
public class GatewayMqttClientComponent extends MqttClientComponent<GatewayMqttClientMessage> {

    private List<GatewayProperties.GatewayMqttConnectProperties> properties;

    public GatewayMqttClientComponent(List<GatewayProperties.GatewayMqttConnectProperties> properties) {
        super(null);
        this.properties = properties;
    }

    @Override
    public void init(Object... args) {
        if(!CollectionUtils.isEmpty(properties)) {
            properties.forEach(item -> {
                if(item != null) {
                    MqttClient newClient = createNewClient(item);
                    newClient.init((NioEventLoopGroup) args[0]);
                    newClient.connect(null, 3000);
                }
            });

            // 定时重发处理
            resendMsgSchedule((NioEventLoopGroup) args[0]);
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
    public AbstractProtocol getProtocol(GatewayMqttClientMessage message) {
        return null;
    }

    @Override
    protected void doSubscribe(MqttMessageBuilders.SubscribeBuilder subscribe, MqttConnectProperties client) {

    }

    @Override
    public void afterPropertiesSet() throws Exception { }
}
