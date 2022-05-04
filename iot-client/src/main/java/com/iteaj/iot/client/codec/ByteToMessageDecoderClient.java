package com.iteaj.iot.client.codec;

import com.iteaj.iot.SocketMessage;
import com.iteaj.iot.client.ClientConnectProperties;
import com.iteaj.iot.client.TcpSocketClient;
import com.iteaj.iot.client.component.TcpClientComponent;
import com.iteaj.iot.codec.adapter.ByteToMessageDecoderAdapter;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;

public class ByteToMessageDecoderClient extends TcpSocketClient {

    public ByteToMessageDecoderClient(TcpClientComponent clientComponent, ClientConnectProperties config) {
        super(clientComponent, config);
    }

    @Override
    protected ByteToMessageDecoderAdapter createProtocolDecoder() {
        final TcpClientComponent clientComponent = this.getClientComponent();
        return new ByteToMessageDecoderAdapter() {

            @Override
            public SocketMessage proxy(ChannelHandlerContext ctx, ByteBuf decode) throws Exception {
                return clientComponent.proxy(ctx, decode);
            }

            @Override
            public SocketMessage createMessage(byte[] message) {
                return clientComponent.createMessage(message);
            }

            @Override
            public SocketMessage doTcpDecode(ChannelHandlerContext ctx, ByteBuf in) {
                return clientComponent.doTcpDecode(ctx, in);
            }

            @Override
            public Class<? extends SocketMessage> getMessageClass() {
                return clientComponent.getMessageClass();
            }
        };
    }
}
