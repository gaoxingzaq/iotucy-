package com.iteaj.iot.test.mqtt;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.iteaj.iot.client.ClientComponent;
import com.iteaj.iot.client.IotClientBootstrap;
import com.iteaj.iot.client.mqtt.impl.DefaultMqttMessage;
import com.iteaj.iot.client.mqtt.impl.DefaultMqttSubscribeProtocol;
import com.iteaj.iot.client.mqtt.impl.MqttSubscribeListener;
import com.iteaj.iot.test.TestConst;
import io.netty.handler.codec.mqtt.MqttQoS;
import io.netty.handler.codec.mqtt.MqttTopicSubscription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnExpression("${iot.test.client:false} and ${iot.test.mqtt.start:false}")
public class MqttSubscribeTestListener implements MqttSubscribeListener {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public MqttTopicSubscription topic() {
        return new MqttTopicSubscription("test/iot/#", MqttQoS.AT_LEAST_ONCE);
    }

    @Override
    public void onSubscribe(DefaultMqttSubscribeProtocol protocol) {
        DefaultMqttMessage mqttMessage = protocol.requestMessage();
        ClientComponent component = IotClientBootstrap.getClientComponent(DefaultMqttMessage.class);
        JSONObject jsonObject = JSONUtil.parseObj(new String(mqttMessage.getMessage()));
        if(jsonObject.containsKey("equipCode")) {
            logger.info(TestConst.LOGGER_PROTOCOL_DESC, component.getName()
                    , "subscribe("+protocol.getTopic()+")", protocol.getEquipCode(), "-", "通过" );
        }
    }
}
