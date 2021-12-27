package com.iteaj.iot.test.server.line;

import com.iteaj.iot.consts.ExecStatus;
import com.iteaj.iot.server.ServerProtocolHandle;
import com.iteaj.iot.test.TestConst;
import com.iteaj.iot.test.message.line.LineMessage;
import com.iteaj.iot.test.message.line.LineMessageHead;
import com.iteaj.iot.test.server.line.protocol.LineClientInitiativeProtocol;
import com.iteaj.iot.test.server.line.protocol.LineServerInitiativeProtocol;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

public class ServerLineBasedHandle implements ServerProtocolHandle<LineClientInitiativeProtocol> {

    private Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired(required = false)
    private TestLineBasedFrameDecoderComponent component;

    @Override
    public Object handle(LineClientInitiativeProtocol initiativeProtocol) {
        LineMessage lineMessage = initiativeProtocol.requestMessage();
        LineMessageHead head = lineMessage.getHead();

        new LineServerInitiativeProtocol(head.getEquipCode()).request(protocol -> {
            LineMessageHead request = protocol.requestMessage().getHead();
            LineMessageHead response = protocol.responseMessage().getHead();

            String messageId = request.getMessageId();
            if(protocol.getExecStatus() == ExecStatus.success) {
                logger.info(TestConst.LOGGER_PROTOCOL_DESC, component.getName(), "服务端测试",
                        head.getEquipCode(), messageId, "通过");
            } else {
                logger.error(TestConst.LOGGER_PROTOCOL_DESC, component.getName(), "服务端测试",
                        head.getEquipCode(), messageId, "失败("+protocol.getExecStatus().desc+")");
            }

            return null;
        });

        return null;
    }
}
