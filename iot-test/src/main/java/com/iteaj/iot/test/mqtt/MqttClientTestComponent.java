package com.iteaj.iot.test.mqtt;

import com.iteaj.iot.AbstractProtocol;
import com.iteaj.iot.client.mqtt.MqttClientComponent;
import com.iteaj.iot.client.mqtt.MqttConnectProperties;
import com.iteaj.iot.client.mqtt.message.MqttMessageHead;
import com.iteaj.iot.test.TestMultiClientManager;
import com.iteaj.iot.test.TestProtocolType;
import io.netty.handler.codec.mqtt.MqttMessageBuilders;
import io.netty.handler.codec.mqtt.MqttQoS;
import io.netty.handler.codec.mqtt.MqttTopicSubscription;

import java.util.ArrayList;
import java.util.List;

public class MqttClientTestComponent extends MqttClientComponent<MqttClientTestMessage> {

    public static final String WillTopic = "/willTopic/#";

    public MqttClientTestComponent() { }

    public MqttClientTestComponent(MqttConnectProperties config) {
        super(config, new TestMultiClientManager());
    }

    @Override
    protected List<MqttTopicSubscription> doSubscribe(MqttConnectProperties client) {
        List<MqttTopicSubscription> subscriptionList = new ArrayList<>();
        // 订阅客户端下线的遗嘱
        if(client.getWillTopic() == null) {
            subscriptionList.add(new MqttTopicSubscription(WillTopic, MqttQoS.AT_MOST_ONCE));

            // 订阅对应的Qos等级
            subscriptionList.add(new MqttTopicSubscription(MqttClientTestHandle.AT_MOST_ONCE_TOPIC, MqttQoS.AT_MOST_ONCE));
            subscriptionList.add(new MqttTopicSubscription(MqttClientTestHandle.EXACTLY_ONCE_TOPIC, MqttQoS.EXACTLY_ONCE));
            subscriptionList.add(new MqttTopicSubscription(MqttClientTestHandle.AT_LEAST_ONCE_TOPIC, MqttQoS.AT_LEAST_ONCE));
        }

        return subscriptionList;
    }

    @Override
    public String getName() {
        return "mqtt协议";
    }

    @Override
    public String getDesc() {
        return "用于测试mqtt协议";
    }

    @Override
    public AbstractProtocol getProtocol(MqttClientTestMessage message) {
        MqttMessageHead head = message.getHead();
        if(head.getType() == TestProtocolType.CIReq) {
            return remove(head.getMessageId());
        } else if(head.getType() == TestProtocolType.PIReq){
            return new MqttSubscribeTestProtocol(message);
        } else if(head.getType() == TestProtocolType.WillTop) {
            return new MqttSubscribeTestProtocol(message);
        } else {
            return null;
        }
    }
}
