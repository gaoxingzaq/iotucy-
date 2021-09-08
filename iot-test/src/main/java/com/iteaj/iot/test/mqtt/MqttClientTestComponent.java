package com.iteaj.iot.test.mqtt;

import com.iteaj.iot.Message;
import com.iteaj.iot.client.mqtt.MqttClientComponent;
import com.iteaj.iot.client.mqtt.MqttConnectProperties;
import com.iteaj.iot.AbstractProtocol;
import com.iteaj.iot.config.ConnectProperties;
import com.iteaj.iot.test.TestMultiClientManager;
import com.iteaj.iot.test.TestProtocolType;
import io.netty.handler.codec.mqtt.MqttMessageBuilders;
import io.netty.handler.codec.mqtt.MqttQoS;

public class MqttClientTestComponent extends MqttClientComponent<MqttClientTestMessage> {

    public MqttClientTestComponent(MqttConnectProperties config) {
        super(config, new TestMultiClientManager());
    }

    @Override
    protected void doSubscribe(MqttMessageBuilders.SubscribeBuilder subscribe, MqttConnectProperties client) {
        // 测试服务端响应给客户端
        subscribe.addSubscription(MqttQoS.AT_LEAST_ONCE, "least");
        subscribe.addSubscription(MqttQoS.EXACTLY_ONCE, "exactly");

        // 测试broker主动请求
        subscribe.addSubscription(MqttQoS.EXACTLY_ONCE, "broker");
        subscribe.addSubscription(MqttQoS.AT_MOST_ONCE, client.getWillTopic());
    }

    @Override
    public String getName() {
        return "mqtt客户端测试";
    }

    @Override
    public String getDesc() {
        return "用于测试mqtt协议";
    }

    @Override
    public AbstractProtocol getProtocol(MqttClientTestMessage message) {
        Message.MessageHead head = message.getHead();
        if(head.getType() == TestProtocolType.CIReq) {
            return remove(message.getHead().getMessageId());
        } else if(head.getType() == TestProtocolType.PIReq){
            return new MqttBrokerPublishTestProtocol(message);
        } else if(head.getType() == TestProtocolType.WillTop) {
            return new MqttBrokerPublishTestProtocol(message);
        } else {
            return null;
        }
    }
}
