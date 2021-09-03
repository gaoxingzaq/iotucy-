package com.iteaj.iot.client.mqtt;

import com.iteaj.iot.client.TcpSocketClient;
import com.iteaj.iot.client.mqtt.message.MqttClientMessageAbstract;
import com.iteaj.iot.client.protocol.ClientSocketProtocol;
import com.iteaj.network.ProtocolException;
import com.iteaj.network.client.ClientMessage;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInboundHandler;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.handler.codec.mqtt.*;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * 基于mqtt协议的客户端
 * @see MqttConnectProperties#getWriterIdleTime() 作为keepAlive字段 单位毫秒
 * 详情资料{@code https://blog.csdn.net/weixin_40973138/article/details/90036953}
 * @see MqttEncoder
 * @see MqttDecoder
 */
public class MqttClient extends TcpSocketClient {

    public MqttClient(MqttClientComponent clientComponent, MqttConnectProperties config) {
        super(clientComponent, config);
    }

    @Override
    protected ChannelInboundHandler getClientProtocolDecoder() {
        return new MqttDecoder();
    }

    @Override
    protected ChannelOutboundHandlerAdapter getClientProtocolEncoder() {
        return MqttEncoder.INSTANCE;
    }

    /**
     * 新增MqttMessage到MqttClientMessage的处理器
     * @param channel
     */
    @Override
    protected void doInitChannel(Channel channel) {
        channel.pipeline().addLast(new MqttMessageToClientMessageHandler(getClientComponent()));
    }

    /**
     * 连接成功后发起 connect 请求
     * @param future
     */
    @Override
    public void successCallback(ChannelFuture future) {
        boolean willFlag = getConfig().getWillMessage() != null && getConfig().getWillTopic() != null;
        // 写超时作为保活时间
        long seconds = TimeUnit.MILLISECONDS.toSeconds(getConfig().getWriterIdleTime());

        MqttConnectMessage connectMessage = MqttMessageBuilders.connect()
                .willFlag(willFlag)
                .willQoS(getConfig().getQos())
                .clientId(getConfig().getClientId())
                .username(getConfig().getUsername())
                .password(getConfig().getPassword())
                .willTopic(getConfig().getWillTopic())
                .willRetain(getConfig().isWillRetain())
                .willMessage(getConfig().getWillMessage())
                .protocolVersion(getConfig().getVersion())
                .cleanSession(getConfig().isCleanSession())
                .hasUser(getConfig().getUsername() != null)
                .keepAlive(Long.valueOf(seconds).intValue())
                .hasPassword(getConfig().getPassword() != null)
                .build();

        this.getChannel().writeAndFlush(connectMessage);
    }

    @Override
    public void disconnect() {
        MqttFixedHeader header = new MqttFixedHeader(MqttMessageType.DISCONNECT
                ,false, MqttQoS.AT_LEAST_ONCE, false, 0);
        MqttMessage disconnectMqttMessage = new MqttMessage(header);

        // 发送断开连接报文
        this.getChannel().writeAndFlush(disconnectMqttMessage).addListener(future -> {
            if(future.isSuccess()) {
                getClientComponent().removeClient(getConfig());
            } else {
                logger.warn("mqtt客户端({}) 断开失败");
            }
        });
    }

    @Override
    public ChannelFuture writeAndFlush(ClientSocketProtocol clientProtocol) {
        ClientMessage clientMessage = clientProtocol.requestMessage();
        try {
            /**
             * 只适用于发布类型
             * @see MqttMessageType#PUBLISH
             */
            if(clientMessage instanceof MqttClientMessageAbstract) {
                MqttMessage mqttMessage = buildPublishMqttMessage((MqttClientMessageAbstract) clientMessage);
                return this.getChannel().writeAndFlush(mqttMessage);
            } else {
                throw new ProtocolException("mqtt客户端只支持报文类型[MqttClientMessage]");
            }
        } catch (IOException e) {
            throw new ProtocolException("写报文失败", e);
        }
    }

    /**
     * 构建要发布的报文
     * @param message
     * @return
     * @throws IOException
     */
    protected MqttMessage buildPublishMqttMessage(MqttClientMessageAbstract message) throws IOException {
        if(message.getMessage() == null) {
            message.build();
        }

        return MqttMessageBuilders.publish()
                .qos(message.getQos())
                .topicName(message.getTopic())
                .retained(message.isRetained())
                .messageId(Integer.valueOf(message.getMessageId()))
                .payload(Unpooled.wrappedBuffer(message.getMessage()))
                .build();
    }

    @Override
    public MqttConnectProperties getConfig() {
        return (MqttConnectProperties) super.getConfig();
    }

    @Override
    public MqttClientComponent getClientComponent() {
        return (MqttClientComponent) super.getClientComponent();
    }
}
