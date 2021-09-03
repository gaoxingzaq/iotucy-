package com.iteaj.iot.client.mqtt;

import com.iteaj.iot.client.TcpSocketClient;
import com.iteaj.iot.client.component.TcpClientComponent;
import com.iteaj.iot.client.mqtt.message.MqttClientMessageAbstract;
import com.iteaj.network.CoreConst;
import com.iteaj.network.client.MultiClientManager;
import com.iteaj.network.config.ConnectProperties;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.DecoderResult;
import io.netty.handler.codec.mqtt.*;
import org.springframework.beans.BeanUtils;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 基于mqtt协议的客户端组件
 * @see MqttClient
 * @param <M>
 */
public abstract class MqttClientComponent<M extends MqttClientMessageAbstract> extends TcpClientComponent<M> {

    private MessageIdManager messageIdManager;

    public MqttClientComponent(MqttConnectProperties config) {
        this(config, new SimpleMessageIdManager());
    }

    public MqttClientComponent(ConnectProperties config, MessageIdManager messageIdManager) {
        super(config);
        this.messageIdManager = messageIdManager;
    }

    public MqttClientComponent(ConnectProperties config, MultiClientManager clientManager, MessageIdManager messageIdManager) {
        super(config, clientManager);
        this.messageIdManager = messageIdManager;
    }

    @Override
    public TcpSocketClient createNewClient(ConnectProperties config) {
        return new MqttClient(this, (MqttConnectProperties) config);
    }

    /**
     * 发送ping请求
     * @param remote
     * @return
     */
    public ChannelFuture ping(MqttConnectProperties... remote) {
        ConnectProperties clientKey = getConfig();
        if(remote != null) {
            clientKey = remote[0];
        }

        MqttClient client = getClient(clientKey);
        if(client != null) {
            return client.getChannel().writeAndFlush(MqttMessage.PINGREQ);
        } else {
            throw new IllegalStateException("获取不到客户端["+clientKey+"]");
        }
    }

    /**
     * 取消订阅
     * @param remote 如果为空则使用{@link #getConfig()}默认地址
     * @return
     */
    public ChannelFuture unsubscribe(String topic, MqttConnectProperties... remote) {
        if(!StringUtils.hasText(topic)) {
            throw new IllegalArgumentException("[topic]必填");
        }

        ConnectProperties clientKey = getConfig();
        if(remote != null) {
            clientKey = remote[0];
        }

        MqttClient client = getClient(clientKey);
        if(client != null) {
            MqttUnsubscribeMessage unsubscribeMessage = MqttMessageBuilders.unsubscribe().addTopicFilter(topic).build();
            return client.getChannel().writeAndFlush(unsubscribeMessage);
        } else {
            throw new IllegalStateException("获取不到客户端["+clientKey+"]");
        }
    }

    /**
     * 服务端的连接确认报文 确认之后我们将发起向服务端订阅的报文
     * @param msg
     * @param ctx
     * @param out
     */
    protected void connAck(MqttConnAckMessage msg, ChannelHandlerContext ctx, List<Object> out) {
        MqttConnectReturnCode mqttConnectReturnCode = msg.variableHeader().connectReturnCode();
        // 连接成功, 发送订阅报文
        if(mqttConnectReturnCode == MqttConnectReturnCode.CONNECTION_ACCEPTED) {
            int messageId = messageIdManager.next();
            MqttMessageBuilders.SubscribeBuilder subscribe = MqttMessageBuilders.subscribe();
            subscribe.messageId(messageId);

            this.doSubscribe(subscribe); // 交由实现者新增订阅
            this.doWriteAndFlush(MqttMessageType.SUBSCRIBE, ctx.channel(), subscribe.build(), messageId);
        } else { // 连接失败信息日志
            logger.warn("mqtt客户端({}) 连接失败 - 类型：{} - 状态: {}", getName(), MqttMessageType.CONNACK, mqttConnectReturnCode);
        }
    }

    /**
     * 新增报文订阅
     * @param subscribe
     */
    protected abstract void doSubscribe(MqttMessageBuilders.SubscribeBuilder subscribe);

    /**
     * 服务端发布报文, 收到服务端发布的报文后, 解析出报文 payload 并组装成MqttClientMessage
     * @param msg
     * @param ctx
     * @param out
     */
    protected void publish(MqttPublishMessage msg, ChannelHandlerContext ctx, List<Object> out) throws Exception {
        Class<M> messageClass = getMessageClass();
        String topicName = msg.variableHeader().topicName();

        try {
            /**
             * @see MqttClientMessageAbstract#MqttClientMessageAbstract(byte[], String)
             */
            out.add(BeanUtils.instantiateClass(messageClass.getConstructor(MqttPublishMessage.class), msg.payload(), topicName).build());
        } catch (NoSuchMethodException e) {
            throw new NoSuchMethodException("没有找到匹配的构造函数["+messageClass.getSimpleName()+"(MqttMessage)]");
        }
    }

    /**
     * 客户端发布确认报文(QoS1)
     * @see io.netty.handler.codec.mqtt.MqttQoS#AT_LEAST_ONCE
     * @param msg
     * @param ctx
     * @param out
     */
    protected void pubAck(MqttMessage msg, ChannelHandlerContext ctx, List<Object> out) {

    }

    /**
     * 客户端发布第一次确认(QoS2)
     * @see io.netty.handler.codec.mqtt.MqttQoS#EXACTLY_ONCE
     * @param msg
     * @param ctx
     * @param out
     */
    protected void pubRec(MqttMessage msg, ChannelHandlerContext ctx, List<Object> out) {

    }

    /**
     * 客户端发布第二次确认(QoS2)
     * @see io.netty.handler.codec.mqtt.MqttQoS#EXACTLY_ONCE
     * @param msg
     * @param ctx
     * @param out
     */
    protected void pubRel(MqttMessage msg, ChannelHandlerContext ctx, List<Object> out) {

    }

    /**
     * 客户端发布第三次确认(QoS2)
     * @see io.netty.handler.codec.mqtt.MqttQoS#EXACTLY_ONCE
     * @param msg
     * @param ctx
     * @param out
     */
    protected void pubComp(MqttMessage msg, ChannelHandlerContext ctx, List<Object> out) {

    }

    /**
     * 服务端响应的订阅确认报文
     * 客户端向服务器发送SUBSCRIBE报文用于创建一个或多个订阅。
     * 在服务器中，会记录这个客户关注的一个或者多个主题，当服务器收到这些主题的PUBLISH报文的时候，将分发应用消息到与之匹配的客户端中。
     * SUBSCRIBE报文支持通配符，也为每个订阅指定了最大的QoS等级，服务器根据这些信息分发应用消息给客户端。
     * SUBSCRIBE报文拥有固定报头、可变报头、有效载荷。
     * 当服务器收到客户端发送的一个SUBSCRIBE报文时，必须向客户端发送一个SUBACK报文响应，同时SUBACK报文必须和等待确认的SUBSCRIBE报文有相同的报文标识符。
     * 如果服务器收到一个SUBSCRIBE报文，报文的主题过滤器与一个现存订阅的主题过滤器相同，那么必须使用新的订阅彻底替换现存的订阅。新订阅的主题过滤器和之前订阅的相同，但是它的最大QoS值可以不同。与这个主题过滤器匹配的任何现存的保留消息必须被重发，但是发布流程不能中断。
     * @param msg
     * @param ctx
     * @param out
     */
    protected void subAck(MqttSubAckMessage msg, ChannelHandlerContext ctx, List<Object> out) {
        int i = msg.variableHeader().messageId();
        MessageMapper mapper = this.getMessageIdManager().remove(Integer.valueOf(i));
        if(mapper != null) {
            DecoderResult decoderResult = msg.decoderResult();
            if(decoderResult.isSuccess()) {
                if(logger.isDebugEnabled()) {
                    ConnectProperties properties = ctx.channel().attr(CoreConst.CLIENT_KEY).get();
                    logger.debug("mqtt客户端({}) 订阅ACK成功 - messageId: {} - 远程主机：{}", getName(), i, properties);
                }
            } else {
                ConnectProperties properties = ctx.channel().attr(CoreConst.CLIENT_KEY).get();
                logger.error("mqtt客户端({}) 订阅ACK失败 - messageId: {} - 远程主机：{}", getName(), i, properties, decoderResult.cause());
            }
        }
    }

    /**
     *  取消订阅确认报文
     * @param msg
     * @param ctx
     * @param out
     */
    protected void unSubAck(MqttUnsubAckMessage msg, ChannelHandlerContext ctx, List<Object> out) {
        DecoderResult result = msg.decoderResult();

    }

    /**
     * 客户端ping响应报文
     * @param msg
     * @param ctx
     * @param out
     */
    protected void pingResp(MqttMessage msg, ChannelHandlerContext ctx, List<Object> out) {

    }

    protected void doWriteAndFlush(MqttMessageType messageType, Channel channel, MqttMessage message, Integer messageId) {
        channel.writeAndFlush(message).addListener(future -> {
            if(future.isSuccess()) {
                if(logger.isDebugEnabled()) {
                    logger.debug("mqtt客户端({}) 写报文成功 - 类型：{} - 报文：{}", getName(),  messageType, message);
                }

                if(messageId != null) {
                    MqttClientComponent.this.getMessageIdManager().add(messageId, new MessageMapper(message));
                }
            } else if(future.cause() != null) {
                logger.error("mqtt客户端({}) 写报文错误 - 类型：{} - 报文：{}", getName(),  messageType, message, future.cause());
            }
        });
    }

    @Override
    public MqttClient getClient(Object clientKey) {
        return (MqttClient) super.getClient(clientKey);
    }

    public MessageIdManager getMessageIdManager() {
        return messageIdManager;
    }
}
