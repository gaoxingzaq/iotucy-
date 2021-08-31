package com.iteaj.network.test.server.line;

import com.iteaj.network.AbstractProtocol;
import com.iteaj.network.config.ConnectProperties;
import com.iteaj.network.server.component.LineBasedFrameDecoderComponent;
import com.iteaj.network.server.protocol.HeartProtocol;
import com.iteaj.network.test.TestProtocolType;
import com.iteaj.network.test.message.line.LineMessage;
import com.iteaj.network.test.message.TMessageHead;
import com.iteaj.network.test.server.line.protocol.LineClientInitiativeProtocol;

/**
 * 测试基于换行符的解码器组件
 * @see LineBasedFrameDecoderComponent
 */
public class TestLineBasedFrameDecoderComponent extends LineBasedFrameDecoderComponent<LineMessage> {

    public TestLineBasedFrameDecoderComponent(ConnectProperties connectProperties) {
        super(connectProperties, 5 * 1024);
    }

    @Override
    public AbstractProtocol getProtocol(LineMessage message) {
        TMessageHead head = message.getHead();
        // 心跳报文
        if(head.getTradeType() == TestProtocolType.Heart) {
            return HeartProtocol.getInstance(message);

            // 此请求属于客户端响应平台
        } else  if(head.getTradeType() == TestProtocolType.PIReq) {
            return remove(head.getMessageId());

            // 客户端主动请求平台的协议
        } else {
            return new LineClientInitiativeProtocol(message);
        }
    }

    @Override
    public String getDesc() {
        return "测试服务端换行符解码器";
    }

    @Override
    public String getName() {
        return "换行符解码组件";
    }
}
