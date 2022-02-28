package com.iteaj.iot.test.modbus;

import com.iteaj.iot.modbus.client.message.ModbusTcpMessage;

public class ModbusTestMessage extends ModbusTcpMessage {

    public ModbusTestMessage(byte[] message) {
        super(message);
    }
}
