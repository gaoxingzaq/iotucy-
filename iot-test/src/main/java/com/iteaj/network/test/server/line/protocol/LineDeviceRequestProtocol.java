package com.iteaj.network.test.server.line.protocol;

import com.iteaj.network.server.protocol.DeviceRequestProtocol;
import com.iteaj.network.test.DireType;
import com.iteaj.network.test.MessageCreator;
import com.iteaj.network.test.server.line.LineMessage;

/**
 * 设备请求平台的测试协议
 */
public class LineDeviceRequestProtocol extends DeviceRequestProtocol<LineMessage> {

    public LineDeviceRequestProtocol(LineMessage requestMessage) {
        super(requestMessage);
    }

    @Override
    protected LineMessage doBuildResponseMessage() {
        return MessageCreator.lineBuild(getEquipCode(), DireType.PRes, requestMessage());
    }

    @Override
    protected void resolverRequestMessage(LineMessage requestMessage) {
        /*doing nothing*/
    }

    @Override
    public DireType protocolType() {
        return DireType.DReq;
    }

}
