package com.iteaj.iot.modbus.server.rtu;

import com.iteaj.iot.modbus.server.tcp.ModbusTcpBody;
import com.iteaj.iot.modbus.server.tcp.ModbusTcpHeader;
import com.iteaj.iot.modbus.server.tcp.ModbusTcpMessage;
import com.iteaj.iot.server.ServerMessage;

public abstract class ModbusRtuServerMessage extends ServerMessage implements ModbusRtuMessage {

    private String equipCode;

    public ModbusRtuServerMessage(byte[] message) {
        super(message);
    }

    public ModbusRtuServerMessage(String equipCode) {
        super(EMPTY);
        this.equipCode = equipCode;
    }

    protected ModbusRtuServerMessage(ModbusRtuHeader head) {
        super(head);
    }

    protected ModbusRtuServerMessage(ModbusRtuHeader head, ModbusRtuBody body) {
        super(head, body);
    }

    @Override
    protected MessageHead doBuild(byte[] message) {
        this.messageBody = ModbusTcpBody.buildResponseBody(message);

        ModbusRtuHeader rtuHeader = ModbusRtuHeader.buildResponseHeader(message);
        rtuHeader.setEquipCode(this.equipCode);
        return rtuHeader.buildMessageId();
    }

    public String getEquipCode() {
        return equipCode;
    }

    public void setEquipCode(String equipCode) {
        this.equipCode = equipCode;
    }

    @Override
    public ModbusRtuBody getBody() {
        return (ModbusRtuBody) super.getBody();
    }

    @Override
    public ModbusRtuHeader getHead() {
        return (ModbusRtuHeader) super.getHead();
    }
}
