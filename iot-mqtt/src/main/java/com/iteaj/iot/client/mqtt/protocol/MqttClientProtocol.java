package com.iteaj.iot.client.mqtt.protocol;

import com.iteaj.iot.client.IotClientBootstrap;
import com.iteaj.iot.client.SocketClient;
import com.iteaj.iot.client.protocol.ClientInitiativeProtocol;
import com.iteaj.network.AbstractProtocol;
import com.iteaj.network.ProtocolException;
import com.iteaj.network.client.ClientMessage;
import io.netty.channel.ChannelFuture;

public abstract class MqttClientProtocol extends ClientInitiativeProtocol {

    private String topicName;

    public MqttClientProtocol(String topicName) {
        this.topicName = topicName;
    }

    public MqttClientProtocol(String equipCode, String topicName) {
        this.topicName = topicName;
    }

    @Override
    public MqttClientProtocol request() throws ProtocolException {
        AbstractProtocol abstractProtocol = buildRequestMessage();
        if(abstractProtocol == null) throw new ProtocolException("构建协议失败");

        SocketClient client = getIotClient();
        ChannelFuture channelFuture = client.getChannel().writeAndFlush(this);

        if(logger.isDebugEnabled()) {
        }

        if(channelFuture != null && isRelation()) {
            IotClientBootstrap.getProtocolFactory((Class<? extends ClientMessage>) requestMessage.getClass())
                    .add(relationKey(), this, getTimeout());
        }

        return this;
    }

    @Override
    public MqttClientProtocol buildRequestMessage() {
//        this.messageData = this.doBuildRequestMessage();
        return this;
    }

//    public abstract MessageData doBuildRequestMessage();

    @Override
    protected abstract String getMessageId();

    public String getTopicName() {
        return topicName;
    }

    public void setTopicName(String topicName) {
        this.topicName = topicName;
    }
}
