package com.iteaj.network.test.client.line;

import com.iteaj.iot.client.component.SingleTcpClientComponent;
import com.iteaj.network.AbstractProtocol;
import com.iteaj.network.codec.IotMessageDecoder;
import com.iteaj.network.codec.adapter.LineBasedFrameMessageDecoderAdapter;
import com.iteaj.network.config.ConnectProperties;

public class LineClientComponent extends SingleTcpClientComponent<LineClientMessage> {

    public LineClientComponent(ConnectProperties config) {
        super(config);
    }

    @Override
    public String getName() {
        return "客户端换行符解码器测试";
    }

    @Override
    public AbstractProtocol getProtocol(LineClientMessage message) {
        return remove(message.getMessageId());
    }

    @Override
    protected IotMessageDecoder getClientProtocolDecoder() {
        return new LineBasedFrameMessageDecoderAdapter(1024);
    }
}
