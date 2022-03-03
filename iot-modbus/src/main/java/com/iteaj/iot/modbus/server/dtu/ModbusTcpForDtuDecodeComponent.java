package com.iteaj.iot.modbus.server.dtu;

import com.iteaj.iot.AbstractProtocol;
import com.iteaj.iot.config.ConnectProperties;
import com.iteaj.iot.server.dtu.LengthFieldBasedFrameForDtuDecoderComponent;
import com.iteaj.iot.server.dtu.message.DtuMessageHead;

public class ModbusTcpForDtuDecodeComponent extends LengthFieldBasedFrameForDtuDecoderComponent<ModbusTcpForDtuMessage> {

    public ModbusTcpForDtuDecodeComponent(ConnectProperties connectProperties) {
        super(connectProperties, 512, 4, 2, 0, 0, true);
    }

    public ModbusTcpForDtuDecodeComponent(ConnectProperties connectProperties, int maxFrameLength) {
        super(connectProperties, maxFrameLength, 4, 2, 0, 0, true);
    }

    @Override
    public String getDesc() {
        return "使用Dtu连网且基于标准Modbus Tcp协议的iot实现";
    }

    @Override
    public String getName() {
        return "ModbusTcpForDtu";
    }

    @Override
    public AbstractProtocol doGetProtocol(DtuMessageHead head, ModbusTcpForDtuMessage message) {
        return remove(head.getMessageId());
    }
}
