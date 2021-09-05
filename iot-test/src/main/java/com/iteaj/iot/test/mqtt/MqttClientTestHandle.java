package com.iteaj.iot.test.mqtt;

import com.iteaj.iot.Message;
import com.iteaj.iot.client.ClientProtocolHandle;
import com.iteaj.iot.test.TestConst;
import io.netty.handler.codec.mqtt.MqttQoS;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.time.Duration;
import java.time.Instant;

/**
 * create time: 2021/9/3
 *
 * @author iteaj
 * @since 1.0
 */
public class MqttClientTestHandle implements ClientProtocolHandle<MqttPublishTestProtocol>, InitializingBean {

    @Autowired
    private ThreadPoolTaskScheduler scheduler;
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public Object handle(MqttPublishTestProtocol protocol) {
        return null;
    }

    @Override
    public void afterPropertiesSet() throws Exception {

        scheduler.scheduleAtFixedRate(() -> {
            try {
                // 测试最多发送一次报文
                new MqttPublishTestProtocol(MqttQoS.AT_MOST_ONCE, "most").request(protocol -> {
                    final Message.MessageHead head = protocol.requestMessage().getHead();
                    logger.info(TestConst.LOGGER_PROTOCOL_DESC, "mqtt协议", MqttQoS.AT_MOST_ONCE
                            , head.getEquipCode(), head.getMessageId(), protocol.getExecStatus().desc);
                    return null;
                });
                Thread.sleep(1000);

                // 最少发送一次报文
                new MqttPublishTestProtocol(MqttQoS.AT_LEAST_ONCE, "least").request(protocol -> {
                    final Message.MessageHead head = protocol.requestMessage().getHead();
                    logger.info(TestConst.LOGGER_PROTOCOL_DESC, "mqtt协议", MqttQoS.AT_LEAST_ONCE
                            , head.getEquipCode(), head.getMessageId(), protocol.getExecStatus().desc);
                    return null;
                });
                Thread.sleep(2000);

                // 确保一定发送一次
                new MqttPublishTestProtocol(MqttQoS.EXACTLY_ONCE, "exactly").request(protocol -> {
                    final Message.MessageHead head = protocol.requestMessage().getHead();
                    logger.info(TestConst.LOGGER_PROTOCOL_DESC, "mqtt协议", MqttQoS.EXACTLY_ONCE
                            , head.getEquipCode(), head.getMessageId(), protocol.getExecStatus().desc);
                    return null;
                });
                Thread.sleep(3000);
            } catch (Exception e) {
                e.printStackTrace();
            }


        }, Instant.now().plusSeconds(18), Duration.ofSeconds(30));
    }
}
