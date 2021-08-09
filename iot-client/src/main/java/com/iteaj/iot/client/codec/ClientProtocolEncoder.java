package com.iteaj.iot.client.codec;

import com.iteaj.network.client.ClientComponent;
import com.iteaj.iot.client.udp.UdpRequestProtocol;
import com.iteaj.network.ProtocolException;
import com.iteaj.network.client.AbstractClientProtocol;
import com.iteaj.network.message.UnParseBodyMessage;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;

import java.util.List;

public class ClientProtocolEncoder extends MessageToMessageEncoder<AbstractClientProtocol> {

    private ClientComponent clientComponent;

    public ClientProtocolEncoder(ClientComponent clientComponent) {
        this.clientComponent = clientComponent;
    }

    @Override
    protected void encode(ChannelHandlerContext ctx, AbstractClientProtocol protocol, List<Object> out) throws Exception {
        if(protocol.isRelation()) {
            if(protocol.relationKey() == null) {
                throw new ProtocolException("不存在关联Key");
            }

            clientComponent.protocolFactory().add((String) protocol.relationKey(), protocol, protocol.getTimeout());
        }

        // Udp协议直接写出
        if(protocol instanceof UdpRequestProtocol) {
            out.add(((UdpRequestProtocol<?>) protocol).getPacket());
        } else { // Tcp报文
            // 构建实体报文到二进制报文
            UnParseBodyMessage message = protocol.requestMessage().build();
            out.add(Unpooled.wrappedBuffer(message.getMessage()));
        }
    }
}
