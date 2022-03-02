package com.iteaj.iot.modbus.server.dtu;

import com.iteaj.iot.server.dtu.message.DtuMessage;
import com.iteaj.iot.server.dtu.message.DtuMessageHead;

public class ModbusTcpDtuMessage extends DtuMessage {
    public ModbusTcpDtuMessage(byte[] message) {
        super(message);
    }

    public ModbusTcpDtuMessage(DtuMessageHead head) {
        super(head);
    }

    public ModbusTcpDtuMessage(DtuMessageHead head, MessageBody body) {
        super(head, body);
    }

    @Override
    protected MessageHead doBuild(byte[] message) {
        return null;
    }
}
