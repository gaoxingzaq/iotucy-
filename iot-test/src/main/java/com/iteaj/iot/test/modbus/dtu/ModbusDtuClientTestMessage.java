package com.iteaj.iot.test.modbus.dtu;

import com.iteaj.iot.modbus.ModbusTcpBody;
import com.iteaj.iot.modbus.ModbusTcpHeader;
import com.iteaj.iot.modbus.client.message.ModbusTcpClientMessage;

public class ModbusDtuClientTestMessage extends ModbusTcpClientMessage {

    public ModbusDtuClientTestMessage(byte[] message) {
        super(message);
    }

    public ModbusDtuClientTestMessage(ModbusTcpHeader head, ModbusTcpBody body) {
        super(head, body);
    }

    @Override
    public String getEquipCode() {
        return null;
    }
}
