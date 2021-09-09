package com.iteaj.iot.test.modbus;

import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.client.modbus.ModbusCode;
import com.iteaj.iot.client.modbus.ModbusTcpMessageBuilder;
import com.iteaj.iot.client.protocol.ClientInitiativeProtocol;
import com.iteaj.iot.test.TestProtocolType;

public class ModbusStatusProtocol extends ClientInitiativeProtocol<ModbusTestMessage> {

    @Override
    protected ModbusTestMessage doBuildRequestMessage() {
        return ModbusTcpMessageBuilder.buildReadMessage(ModbusTestMessage.class, ModbusCode.Read03, 1, 0, 1);
    }

    @Override
    public void doBuildResponseMessage(ModbusTestMessage responseMessage) {

    }

    @Override
    public ProtocolType protocolType() {
        return TestProtocolType.CIReq;
    }
}
