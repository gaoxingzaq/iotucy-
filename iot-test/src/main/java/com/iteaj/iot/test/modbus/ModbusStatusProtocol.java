package com.iteaj.iot.test.modbus;

import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.client.protocol.ClientInitiativeProtocol;
import com.iteaj.iot.modbus.client.ModbusTcpClientMessageBuilder;
import com.iteaj.iot.modbus.consts.ModbusCode;
import com.iteaj.iot.modbus.consts.ModbusCoilStatus;
import com.iteaj.iot.test.TestProtocolType;

public class ModbusStatusProtocol extends ClientInitiativeProtocol<ModbusTestMessage> {

    private ModbusCode code;

    public ModbusStatusProtocol(ModbusCode code) {
        this.code = code;
    }

    @Override
    protected ModbusTestMessage doBuildRequestMessage() {
        switch (code) {
            case Read01:
                return ModbusTcpClientMessageBuilder.buildRead01Message(ModbusTestMessage.class, (byte) 0x01, 0, 24);
            case Read02:
                return ModbusTcpClientMessageBuilder.buildRead02Message(ModbusTestMessage.class, (byte) 0x01, 0, 18);
            case Read03:
                return ModbusTcpClientMessageBuilder.buildRead03Message(ModbusTestMessage.class, (byte) 0x01, 0, 1);
            case Read04:
                return ModbusTcpClientMessageBuilder.buildRead04Message(ModbusTestMessage.class, (byte) 0x01, 0, 1);
            case Write05:
                return ModbusTcpClientMessageBuilder.buildWrite05Message(ModbusTestMessage.class, (byte) 0x01, 0, ModbusCoilStatus.OFF);
            case Write06:
                return ModbusTcpClientMessageBuilder.buildWrite06Message(ModbusTestMessage.class, (byte) 0x01, 1, new byte[]{(byte) 0x00, (byte) 0x06});
            case Write0F:
                return ModbusTcpClientMessageBuilder.buildWrite0FMessage(ModbusTestMessage.class, (byte) 0x01, 8, 5, new byte[]{(byte) 0x0F});
            case Write10:
                return ModbusTcpClientMessageBuilder.buildWrite10Message(ModbusTestMessage.class, (byte) 0x01, 2, 1, new byte[]{(byte) 0x00, (byte) 0x10});
            default: throw new IllegalStateException("不支持功能码["+code+"]");
        }
    }

    @Override
    public void doBuildResponseMessage(ModbusTestMessage responseMessage) {

    }

    @Override
    public ProtocolType protocolType() {
        return TestProtocolType.CIReq;
    }
}
