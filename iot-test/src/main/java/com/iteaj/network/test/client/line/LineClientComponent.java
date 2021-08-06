package com.iteaj.network.test.client.line;

import com.iteaj.iot.client.TcpClientComponentAdapter;
import com.iteaj.network.AbstractProtocol;
import com.iteaj.network.codec.IotMessageDecoder;
import com.iteaj.network.config.ConnectProperties;

public class LineClientComponent extends TcpClientComponentAdapter<LineClientMessage> {

    public LineClientComponent(IotMessageDecoder messageDecoder, ConnectProperties config) {
        super(messageDecoder, config);
    }

    @Override
    public String getName() {
        return "客户端换行符解码器测试";
    }

    @Override
    public AbstractProtocol getProtocol(LineClientMessage message) {
        return remove(message.getMessageId());
    }
}
