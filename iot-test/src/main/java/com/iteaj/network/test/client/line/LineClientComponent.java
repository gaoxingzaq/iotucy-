package com.iteaj.network.test.client.line;

import com.iteaj.iot.client.ClientComponent;
import com.iteaj.iot.client.IotNettyClient;
import com.iteaj.network.AbstractProtocol;
import com.iteaj.network.ProtocolFactory;
import com.iteaj.network.client.ClientMessage;
import org.springframework.stereotype.Component;

@Component
public class LineClientComponent extends ClientComponent {

    @Override
    protected IotNettyClient createNettyClient() {
        return new LineNettyClient(this);
    }

    @Override
    protected ProtocolFactory createProtocolFactory() {
        return new ProtocolFactory<LineClientMessage>() {

            @Override
            public AbstractProtocol getProtocol(LineClientMessage message) {
                return remove(message.getMessageId());
            }
        };
    }

    @Override
    public String name() {
        return "基于换行符的客户端组件";
    }

    @Override
    public Class<? extends ClientMessage> messageClass() {
        return LineClientMessage.class;
    }
}
