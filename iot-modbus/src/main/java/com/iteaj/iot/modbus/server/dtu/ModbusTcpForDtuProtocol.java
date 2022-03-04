package com.iteaj.iot.modbus.server.dtu;

import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.modbus.ReadPayload;
import com.iteaj.iot.modbus.consts.ModbusCode;
import com.iteaj.iot.modbus.consts.ModbusCoilStatus;
import com.iteaj.iot.modbus.server.ModbusTcpServerMessageBuilder;
import com.iteaj.iot.server.protocol.ServerInitiativeProtocol;

import java.io.IOException;

public class ModbusTcpForDtuProtocol extends ServerInitiativeProtocol<ModbusTcpForDtuMessage> {

    /**
     * 寄存器开始地址
     */
    private int start;

    /**
     * modbus 功能码
     */
    private ModbusCode code;

    private ReadPayload payload;

    protected ModbusTcpForDtuProtocol(ModbusCode code, ModbusTcpForDtuMessage message) {
        this.code = code;
        this.setRequestMessage(message);
    }

    protected ModbusTcpForDtuProtocol(int start, ModbusCode code, ModbusTcpForDtuMessage message) {
        this.start = start;
        this.code = code;
        this.setRequestMessage(message);
    }

    @Override
    protected ModbusTcpForDtuMessage doBuildRequestMessage() throws IOException {
        return this.requestMessage;
    }

    @Override
    protected void doBuildResponseMessage(ModbusTcpForDtuMessage message) {
        if(this.code.getCode() == 0x03 || this.code.getCode() == 0x04) {
            this.payload = new ReadPayload(message.getBody().getContent());
        }
    }

    public ReadPayload getPayload() {
        return payload;
    }

    /**
     * 构建Modbus读线圈协议
     * @see ModbusCode#Read01
     * @param equipCode 要操作的设备的设备编号
     * @param device 从机的设备地址
     * @param start 从哪个寄存器开始读
     * @param bitNum 读多少位(一个字节8位)
     * @return
     */
    public static ModbusTcpForDtuProtocol buildRead01(String equipCode, int device, int start, int bitNum) {
        ModbusTcpForDtuMessage message = ModbusTcpServerMessageBuilder.buildRead01Message(new ModbusTcpForDtuMessage(equipCode), device, start, bitNum);
        return new ModbusTcpForDtuProtocol(ModbusCode.Read01, message);
    }

    /**
     * 构建Modbus读线圈协议
     * @see ModbusCode#Read02
     * @param equipCode 要操作的设备的设备编号
     * @param device 从机的设备地址
     * @param start 从哪个寄存器开始读
     * @param bitNum 读多少位(一个字节8位)
     * @return
     */
    public static ModbusTcpForDtuProtocol buildRead02(String equipCode, int device, int start, int bitNum) {
        ModbusTcpForDtuMessage message = ModbusTcpServerMessageBuilder.buildRead02Message(new ModbusTcpForDtuMessage(equipCode), device, start, bitNum);
        return new ModbusTcpForDtuProtocol(ModbusCode.Read02, message);
    }

    /**
     * 构建Modbus读保持寄存器报文
     * @param equipCode 要操作的设备的设备编号
     * @param device 从机的设备地址
     * @param start 从哪个寄存器开始读
     * @param num 读几个寄存器
     * @return
     */
    public static ModbusTcpForDtuProtocol buildRead03(String equipCode, int device, int start, int num) {
        ModbusTcpForDtuMessage message = ModbusTcpServerMessageBuilder.buildRead03Message(new ModbusTcpForDtuMessage(equipCode), device, start, num);
        return new ModbusTcpForDtuProtocol(start, ModbusCode.Read03, message);
    }

    /**
     * 构建Modbus读输入寄存器协议
     * @param equipCode 要操作的设备的设备编号
     * @param device 从机的设备地址 (1-255)
     * @param start 从哪个寄存器开始读 (1-65535)
     * @param num 读几个寄存器(1-2000)
     * @return
     */
    public static ModbusTcpForDtuProtocol buildRead04(String equipCode, int device, int start, int num) {
        ModbusTcpForDtuMessage message = ModbusTcpServerMessageBuilder.buildRead04Message(new ModbusTcpForDtuMessage(equipCode), device, start, num);
        return new ModbusTcpForDtuProtocol(start, ModbusCode.Read04, message);
    }

    /**
     * 构建Modbus写单个线圈报文
     * @param equipCode 要操作的设备的设备编号
     * @param device 访问的设备
     * @param start 从哪个寄存器开始写
     * @param status 写内容
     * @return
     */
    public static ModbusTcpForDtuProtocol buildWrite05(String equipCode, int device, int start, ModbusCoilStatus status) {
        ModbusTcpForDtuMessage message = ModbusTcpServerMessageBuilder.buildWrite05Message(new ModbusTcpForDtuMessage(equipCode), device, start, status);
        return new ModbusTcpForDtuProtocol(ModbusCode.Write05, message);
    }

    /**
     * 构建Modbus写单个寄存器报文
     * @param equipCode 要操作的设备的设备编号
     * @param device 从机的设备地址 (1-255)
     * @param start 从哪个寄存器开始写 (1-65535)
     * @param write 写内容
     * @return
     */
    public static ModbusTcpForDtuProtocol buildWrite06(String equipCode, int device, int start, byte[] write) {
        ModbusTcpForDtuMessage message = ModbusTcpServerMessageBuilder.buildWrite06Message(new ModbusTcpForDtuMessage(equipCode), device, start, write);
        return new ModbusTcpForDtuProtocol(ModbusCode.Write06, message);
    }

    /**
     * 构建Modbus写多个寄存器报文
     * @param equipCode 要操作的设备的设备编号
     * @param device 从机的设备地址 (1-255)
     * @param start 从哪个寄存器开始写
     * @param bitNum 写几位
     * @param status 写到设备的内容 1. ON  0. OFF
     * @return
     */
    public static ModbusTcpForDtuProtocol buildWrite0F(String equipCode, int device, int start, int bitNum, byte[] status) {
        ModbusTcpForDtuMessage message = ModbusTcpServerMessageBuilder.buildWrite0FMessage(new ModbusTcpForDtuMessage(equipCode), device, start, bitNum, status);
        return new ModbusTcpForDtuProtocol(ModbusCode.Write0F, message);
    }

    /**
     * 构建Modbus写多个寄存器报文
     * @param equipCode 要操作的设备的设备编号
     * @param device 从机的设备地址 (1-255)
     * @param start 从哪个寄存器开始写
     * @param num 写几个寄存器
     * @param write 写到设备的内容
     * @return
     */
    public static ModbusTcpForDtuProtocol buildWrite10(String equipCode, int device, int start, int num, byte[] write) {
        ModbusTcpForDtuMessage message = ModbusTcpServerMessageBuilder.buildWrite10Message(new ModbusTcpForDtuMessage(equipCode), device, start, num, write);
        return new ModbusTcpForDtuProtocol(ModbusCode.Write10, message);
    }

    @Override
    public ProtocolType protocolType() {
        return this.code;
    }
}
