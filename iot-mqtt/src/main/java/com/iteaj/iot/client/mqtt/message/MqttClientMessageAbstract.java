package com.iteaj.iot.client.mqtt.message;

import com.iteaj.iot.client.mqtt.MqttClientComponent;
import com.iteaj.network.client.ClientMessage;
import com.iteaj.network.message.UnParseBodyMessage;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.mqtt.MqttMessage;
import io.netty.handler.codec.mqtt.MqttPublishMessage;
import io.netty.handler.codec.mqtt.MqttQoS;

import java.io.IOException;
import java.net.ProtocolException;
import java.util.List;

/**
 * 基于mqtt协议的客户端报文, 用于mqtt publish类型
 */
public abstract class MqttClientMessageAbstract extends ClientMessage {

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
     * @see MqttClientComponent#publish(MqttPublishMessage, ChannelHandlerContext, List) 默认使用此构造函数
     */
    public MqttClientMessageAbstract(MqttPublishMessage message) {
        super(EMPTY);
        this.mqttMessage = message;
    }

    public MqttClientMessageAbstract(MessageHead head, String topic) {
        this(head, VOID_MESSAGE_BODY, topic);
    }

    public MqttClientMessageAbstract(MessageHead head, MessageBody body, String topic) {
        super(head, body);
        this.topic = topic;
    }

    @Override
    public UnParseBodyMessage build() throws IOException {
        if(this.mqttMessage != null) {
            this.qos = this.mqttMessage.fixedHeader().qosLevel();
            this.topic = this.mqttMessage.variableHeader().topicName();
            this.retained = this.mqttMessage.fixedHeader().isRetain();

            ByteBuf payload = this.mqttMessage.payload();
            this.message = new byte[payload.readableBytes()];
            payload.readBytes(this.message);
            payload.release();

            this.messageHead = this.doBuild(this.message);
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

    public MqttClientMessageAbstract topic(String topic) {
        this.topic = topic;
        return this;
    }

    public MqttQoS getQos() {
        return qos;
    }

    public MqttClientMessageAbstract qos(MqttQoS qos) {
        this.qos = qos;
        return this;
    }

    public boolean isRetained() {
        return retained;
    }

    public MqttClientMessageAbstract retained(boolean retained) {
        this.retained = retained;
        return this;
    }

    public MqttMessage getMqttMessage() {
        return mqttMessage;
    }
}
