package com.iteaj.iot.test.client.line;

import com.iteaj.iot.client.component.SingleTcpClientComponent;
import com.iteaj.iot.AbstractProtocol;
import com.iteaj.iot.codec.IotMessageDecoder;
import com.iteaj.iot.codec.adapter.LineBasedFrameMessageDecoderAdapter;
import com.iteaj.iot.config.ConnectProperties;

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
