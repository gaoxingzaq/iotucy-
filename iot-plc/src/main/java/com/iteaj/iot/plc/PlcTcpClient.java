package com.iteaj.iot.plc;

import com.iteaj.iot.client.ClientComponent;
import com.iteaj.iot.client.ClientConnectProperties;
import com.iteaj.iot.client.ClientMessage;
import com.iteaj.iot.client.TcpSocketClient;
import com.iteaj.iot.client.protocol.ClientSocketProtocol;
import com.iteaj.iot.config.ConnectProperties;
import com.iteaj.iot.message.DefaultMessageHead;
import io.netty.channel.ChannelFuture;

public abstract class PlcTcpClient extends TcpSocketClient {

    public PlcTcpClient(ClientComponent clientComponent, ClientConnectProperties config) {
        super(clientComponent, config);
    }

    @Override
    public ChannelFuture writeAndFlush(ClientSocketProtocol clientProtocol) {
        if(this.getChannel() != null) {
            // 使用通道id作为messageId
            String messageId = this.getChannel().id().asShortText();
            final ClientMessage clientMessage = clientProtocol.requestMessage();
            DefaultMessageHead head = (DefaultMessageHead) clientMessage.getHead();
            head.setMessageId(messageId);
            clientMessage.setChannelId(messageId);
            head.setEquipCode(this.getConfig().connectKey());
        }

        return super.writeAndFlush(clientProtocol);
    }
}
