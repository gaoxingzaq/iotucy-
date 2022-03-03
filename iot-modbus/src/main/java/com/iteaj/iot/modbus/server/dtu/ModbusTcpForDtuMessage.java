package com.iteaj.iot.modbus.server.dtu;

import com.iteaj.iot.server.dtu.message.DtuMessage;
import com.iteaj.iot.server.dtu.message.DtuMessageHead;

public class ModbusTcpForDtuMessage extends DtuMessage {
    public ModbusTcpForDtuMessage(byte[] message) {
        super(message);
    }

    public ModbusTcpForDtuMessage(DtuMessageHead head) {
        super(head);
    }

    public ModbusTcpForDtuMessage(DtuMessageHead head, MessageBody body) {
        super(head, body);
    }

    @Override
    protected MessageHead doBuild(byte[] message) {
        return null;
    }
}
