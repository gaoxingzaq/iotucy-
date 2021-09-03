package com.iteaj.iot.client.mqtt;

import com.iteaj.iot.client.mqtt.MqttClientComponent;
import com.iteaj.iot.client.mqtt.message.MqttClientMessageAbstract;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import io.netty.handler.codec.mqtt.*;

import java.util.List;

/**
 * 用于处理{@link MqttMessage} 到 {@link MqttClientMessageAbstract} 的解码处理
 */
public class MqttMessageToClientMessageHandler extends MessageToMessageDecoder<MqttMessage> {

    private MqttClientComponent mqttClientComponent;

    public MqttMessageToClientMessageHandler(MqttClientComponent mqttClientComponent) {
        this.mqttClientComponent = mqttClientComponent;
    }

    @Override
    protected void decode(ChannelHandlerContext ctx, MqttMessage msg, List<Object> out) throws Exception {
        MqttMessageType type = msg.fixedHeader().messageType();

        switch (type) {
            // 连接确认
            case CONNACK: mqttClientComponent.connAck((MqttConnAckMessage) msg, ctx, out); break;

            // 发布
            case PUBLISH: mqttClientComponent.publish((MqttPublishMessage) msg, ctx, out); break;

            // 客户端发布确认(QoS1)
            case PUBACK: mqttClientComponent.pubAck(msg, ctx, out); break;

            // 客户端发布 第一次确认(QoS2)
            case PUBREC: mqttClientComponent.pubRec(msg, ctx, out); break;
            // 客户端发布 发布第二次确认(QoS2)
            case PUBREL: mqttClientComponent.pubRel(msg, ctx, out); break;
            // 客户端发布 发布第三次确认(QoS2)
            case PUBCOMP: mqttClientComponent.pubComp(msg, ctx, out); break;

            // 订阅确认
            case SUBACK: mqttClientComponent.subAck((MqttSubAckMessage) msg, ctx, out); break;
            // 取消订阅确认
            case UNSUBACK: mqttClientComponent.unSubAck((MqttUnsubAckMessage) msg, ctx, out); break;

            // ping 响应
            case PINGRESP: mqttClientComponent.pingResp(msg, ctx, out); break;
        }
    }
}
