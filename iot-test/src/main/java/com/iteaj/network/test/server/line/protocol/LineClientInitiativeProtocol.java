package com.iteaj.network.test.server.line.protocol;

import com.iteaj.network.server.component.LineBasedFrameDecoderComponentAdapter;
import com.iteaj.network.server.protocol.ClientInitiativeProtocol;
import com.iteaj.network.test.TestProtocolType;
import com.iteaj.network.test.TestConst;
import com.iteaj.network.test.message.line.LineMessage;
import com.iteaj.network.test.message.line.LineMessageBody;
import com.iteaj.network.test.message.line.LineMessageHead;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 测试{@link LineBasedFrameDecoderComponentAdapter}组件
 * 属于客户端主动请求服务端请求协议
 * @see TestProtocolType#CIReq
 */
public class LineClientInitiativeProtocol extends ClientInitiativeProtocol<LineMessage> {

    public LineClientInitiativeProtocol(LineMessage requestMessage) {
        super(requestMessage);
    }

    @Override
    protected LineMessage doBuildResponseMessage() {
        LineMessageHead head = requestMessage.getHead();
        return new LineMessage(LineMessageHead.build(head.getEquipCode(), head.getMessageId()
                , head.getTradeType()), LineMessageBody.build());
    }

    @Override
    protected void doBuildRequestMessage(LineMessage requestMessage) { }


    @Override
    public TestProtocolType protocolType() {
        return TestProtocolType.CIReq;
    }
}
