package com.iteaj.network.test.server.line.protocol;

import com.iteaj.network.Message;
import com.iteaj.network.server.protocol.DeviceRequestProtocol;
import com.iteaj.network.test.server.line.LineMessage;

/**
 * 测试组件
 */
public abstract class PduDeviceProtocol extends DeviceRequestProtocol<LineMessage> {

    public PduDeviceProtocol(LineMessage requestMessage) {
        super(requestMessage);
    }

    @Override
    protected LineMessage doBuildResponseMessage() {
        return null;
    }

    @Override
    public String getEquipCode() {
        Message.MessageHead head = requestMessage.getHead();
        if(head != null) {
            return head.getEquipCode();
        } else {
            return null;
        }
    }

    @Override
    public abstract PduDeviceProtocol protocolType();

}
