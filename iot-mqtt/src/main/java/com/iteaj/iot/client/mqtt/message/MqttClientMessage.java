package com.iteaj.iot.client.mqtt.message;

import com.iteaj.iot.ProtocolException;
import com.iteaj.iot.client.ClientMessage;
import com.iteaj.iot.client.mqtt.MqttClientComponent;
import com.iteaj.iot.message.UnParseBodyMessage;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.mqtt.MqttMessage;
import io.netty.handler.codec.mqtt.MqttPublishMessage;
import io.netty.handler.codec.mqtt.MqttQoS;

import java.io.IOException;
import java.util.List;

/**
 * 基于mqtt协议的客户端报文, 用于mqtt publish类型
 */
public abstract class MqttClientMessage extends ClientMessage {

    /**
     * @see MqttQoS#AT_MOST_ONCE 服务端将不会确认, 质量最差
     * @see MqttQoS#AT_LEAST_ONCE 服务端将会有一次确认
     * @see MqttQoS#EXACTLY_ONCE 服务端将会有三次确认 等级最高, 保证发布的报文有且只会发布一次
     */
    private MqttQoS qos;

    /**
     * 要发布的订阅主题
     * 支持通配符：# +
     */
    private String topic;

    /**
     * 表示服务器要保留这次推送的信息，如果有新的订阅者出现，就把这消息推送给它。如果不设那么推送至当前订阅的就释放了
     * 注：新订阅者，只会取出最新的一个RETAIN flag = 1的消息推送，不是所有
     */
    private boolean retained;

    /**
     * 源mqtt报文
     */
    private MqttPublishMessage mqttMessage;

    /**
     * 注：此构造函数必须存在于子类中
     * @see MqttClientComponent#publish(MqttPublishMessage, ChannelHandlerContext) 默认使用此构造函数
     */
    public MqttClientMessage(MqttPublishMessage message) {
        super(EMPTY);
        this.mqttMessage = message;
    }

    public MqttClientMessage(MessageHead head, String topic) {
        this(head, VOID_MESSAGE_BODY, MqttQoS.AT_MOST_ONCE, topic);
    }

    public MqttClientMessage(MessageHead head, MqttQoS qos, String topic) {
        super(head);
        this.qos = qos;
        this.topic = topic;
    }

    public MqttClientMessage(MessageHead head, MessageBody body, String topic) {
        this(head, body, MqttQoS.AT_MOST_ONCE, topic);
    }

    public MqttClientMessage(MessageHead head, MessageBody body, MqttQoS qos, String topic) {
        super(head, body);
        this.qos = qos;
        this.topic = topic;
    }

    @Override
    public UnParseBodyMessage build() throws ProtocolException {
        if(this.mqttMessage != null) {
            this.qos = this.mqttMessage.fixedHeader().qosLevel();
            this.topic = this.mqttMessage.variableHeader().topicName();
            this.retained = this.mqttMessage.fixedHeader().isRetain();

            ByteBuf payload = this.mqttMessage.payload();
            this.message = new byte[payload.readableBytes()];
            payload.readBytes(this.message);
            payload.release();

            this.messageHead = this.doBuild(this.message);
            headValidate(this.messageHead);
            return this;
        }

        // 如果实体报文头和报文体存在默认将报文头和报文体的实体报文合并到二进制报文
        // 如果不需要{@like MessageBody} 请设置{@code AbstractMessage#VOID_MESSAGE_BODY}
        if(this.getHead() != null && this.getBody() != null) {
            this.message = doBuild(this.getHead(), this.getBody());
            return this;
        }

        // 其他情况声明异常
        throw new ProtocolException("错误的报文[message == null or head == null or body == null]");
    }

    @Override
    protected abstract MessageHead doBuild(byte[] payload);

    public String getTopic() {
        return topic;
    }

    public MqttClientMessage topic(String topic) {
        this.topic = topic;
        return this;
    }

    public MqttQoS getQos() {
        return qos;
    }

    public MqttClientMessage qos(MqttQoS qos) {
        this.qos = qos;
        return this;
    }

    public boolean isRetained() {
        return retained;
    }

    public MqttClientMessage retained(boolean retained) {
        this.retained = retained;
        return this;
    }

    public MqttPublishMessage getMqttMessage() {
        return mqttMessage;
    }

    public MqttClientMessage setMqttMessage(MqttPublishMessage mqttMessage) {
        this.mqttMessage = mqttMessage;
        return this;
    }
}
