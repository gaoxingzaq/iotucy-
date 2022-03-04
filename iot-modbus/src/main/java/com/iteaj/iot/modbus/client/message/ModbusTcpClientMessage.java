package com.iteaj.iot.modbus.client.message;

import com.iteaj.iot.client.ClientMessage;
import com.iteaj.iot.modbus.ModbusTcpBody;
import com.iteaj.iot.modbus.ModbusTcpHeader;
import com.iteaj.iot.modbus.ModbusTcpMessage;

/**
 * modbus tcp 协议的iot客户端报文
 * @see ModbusTcpMessage modbus协议说明
 */
public abstract class ModbusTcpClientMessage extends ClientMessage implements ModbusTcpMessage {

    public ModbusTcpClientMessage(byte[] message) {
        super(message);
    }

    /**
     * modbus服务响应的报文的报文头
     * @param message
     * @return
     */
    @Override
    protected ModbusTcpHeader doBuild(byte[] message) {
        this.messageBody = ModbusTcpBody.buildResponseBody(message);
        return ModbusTcpHeader.buildResponseHeader(message);
    }

    @Override
    public String getMessageId() {
        return getHead().getMessageId();
    }

    @Override
    public ModbusTcpBody getBody() {
        return (ModbusTcpBody) super.getBody();
    }

    @Override
    public ModbusTcpHeader getHead() {
        return (ModbusTcpHeader) super.getHead();
    }
}
