package com.iteaj.iot.test.mqtt;

import com.iteaj.iot.client.mqtt.impl.DefaultMqttSubscribeProtocol;
import com.iteaj.iot.client.mqtt.impl.MqttSubscribeListener;
import io.netty.handler.codec.mqtt.MqttQoS;
import io.netty.handler.codec.mqtt.MqttTopicSubscription;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnExpression("${iot.test.client:false} and ${iot.test.mqtt.start:false}")
public class MqttSubscribeTestListener implements MqttSubscribeListener {

    @Override
    public MqttTopicSubscription topic() {
        return new MqttTopicSubscription("test/#", MqttQoS.AT_LEAST_ONCE);
    }

    @Override
    public void onSubscribe(DefaultMqttSubscribeProtocol protocol) {
        MqttQoS qoS = protocol.getQoS();
        System.out.println(qoS);
    }
}
