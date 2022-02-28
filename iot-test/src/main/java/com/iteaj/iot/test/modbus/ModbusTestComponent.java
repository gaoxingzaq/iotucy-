package com.iteaj.iot.test.modbus;

import com.iteaj.iot.AbstractProtocol;
import com.iteaj.iot.client.ClientConnectProperties;
import com.iteaj.iot.modbus.client.ModbusTcpClientComponent;

public class ModbusTestComponent extends ModbusTcpClientComponent<ModbusTestMessage> {

    public ModbusTestComponent(ClientConnectProperties config) {
        super(config);
    }

    @Override
    public AbstractProtocol getProtocol(ModbusTestMessage message) {
        return remove(message.getMessageId());
    }

    @Override
    public String getName() {
        return "ModbusTcpClient";
    }
}
