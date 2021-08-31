package com.iteaj.network.test.client.fixed;

import com.iteaj.iot.client.TcpSocketClient;
import com.iteaj.iot.client.component.TcpClientComponent;
import com.iteaj.network.AbstractProtocol;
import com.iteaj.network.config.ConnectProperties;
import com.iteaj.network.test.TestClientManager;
import com.iteaj.network.test.TestProtocolType;

public class FixedLengthClientComponent extends TcpClientComponent<FixedLengthClientMessage> {

    public FixedLengthClientComponent(ConnectProperties config) {
        super(config, new TestClientManager());
    }

    @Override
    public TcpSocketClient createNewClient(ConnectProperties config) {
        return new FixedLengthClient(this, config);
    }

    @Override
    public String getName() {
        return "固定长度解码器组件";
    }

    @Override
    public String getDesc() {
        return "用于测试客户端固定长度解码器[FixedLengthFrameDecoder]";
    }

    @Override
    public AbstractProtocol getProtocol(FixedLengthClientMessage message) {
        TestProtocolType type = message.getHead().getTradeType();
        if(type == TestProtocolType.CIReq) {
            return remove(message.getHead().getMessageId());
        }

        return null;
    }
}
