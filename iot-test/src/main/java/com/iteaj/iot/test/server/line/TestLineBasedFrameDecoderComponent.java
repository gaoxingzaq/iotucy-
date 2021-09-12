package com.iteaj.iot.test.server.line;

import com.iteaj.iot.AbstractProtocol;
import com.iteaj.iot.config.ConnectProperties;
import com.iteaj.iot.gateway.GatewayConfig;
import com.iteaj.iot.gateway.tcp.DefaultGatewayComponent;
import com.iteaj.iot.server.component.LineBasedFrameDecoderComponent;
import com.iteaj.iot.server.protocol.HeartProtocol;
import com.iteaj.iot.test.TestProtocolType;
import com.iteaj.iot.test.message.line.LineMessage;
import com.iteaj.iot.test.message.TMessageHead;
import com.iteaj.iot.test.server.line.protocol.LineClientInitiativeProtocol;

/**
 * 测试基于换行符的解码器 + 网关组件
 * @see LineBasedFrameDecoderComponent
 */
public class TestLineBasedFrameDecoderComponent extends
        LineBasedFrameDecoderComponent<LineMessage> implements DefaultGatewayComponent {

    public TestLineBasedFrameDecoderComponent(ConnectProperties connectProperties) {
        super(connectProperties, 5 * 1024);
    }

    @Override
    public AbstractProtocol getProtocol(LineMessage message) {
        TMessageHead head = message.getHead();
        // 心跳报文
        if(head.getType() == TestProtocolType.Heart) {
            return HeartProtocol.getInstance(message);

            // 此请求属于客户端响应平台
        } else  if(head.getType() == TestProtocolType.PIReq) {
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

    @Override
    public GatewayConfig getGatewayType() {
        return null;
    }
}
