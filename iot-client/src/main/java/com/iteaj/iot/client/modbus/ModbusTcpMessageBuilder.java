package com.iteaj.iot.client.modbus;

import com.iteaj.iot.Message;
import com.iteaj.iot.client.IotClientBootstrap;
import com.iteaj.iot.client.modbus.message.ModbusTcpBody;
import com.iteaj.iot.client.modbus.message.ModbusTcpHeader;
import com.iteaj.iot.client.modbus.message.ModbusTcpMessage;
import org.springframework.beans.BeanUtils;

/**
 * ModbusTcp协议的报文构建
 */
public class ModbusTcpMessageBuilder {

    /**
     * 构建Modbus读报文
     * @param tClass
     * @param code 功能码
     * @param device 访问的设备
     * @param start 从哪个寄存器开始读
     * @param num 读几个寄存器
     * @param <T>
     * @return
     */
    public static <T extends ModbusTcpMessage> T buildReadMessage(Class<T> tClass, ModbusCode code, int device, int start, int num) {
        T t = null;
        try {
            t = BeanUtils.instantiateClass(tClass.getConstructor(byte[].class), Message.EMPTY);
            t.setMessage(null);
            ModbusTcpClientComponent byClass = (ModbusTcpClientComponent)IotClientBootstrap.getClientComponentFactory().getByClass(tClass);

            ModbusTcpBody body = ModbusTcpBody.read(code, (short) start, (short) num);
            ModbusTcpHeader header = ModbusTcpHeader.read((byte) device, byClass.nextId(), (short) body.getLength());
            t.setHead(header);
            t.setBody(body);
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
        return t;
    }

    /**
     * 构建Modbus写报文
     * @param tClass
     * @param code 写功能码
     * @param device 访问的设备
     * @param start 从哪个寄存器开始写
     * @param num 读几个寄存器
     * @param write 写内容
     * @param <T>
     * @return
     */
    public static <T extends ModbusTcpMessage> T buildWriteMessage(Class<T> tClass, ModbusCode code, byte device, short start, short num, byte[] write) {
        T t = null;
        try {
            t = BeanUtils.instantiateClass(tClass.getConstructor(byte[].class), null);
            t.setMessage(null);
            ModbusTcpClientComponent byClass = (ModbusTcpClientComponent)IotClientBootstrap.getClientComponentFactory().getByClass(tClass);

            ModbusTcpBody body = ModbusTcpBody.write(code, start, num, write);
            ModbusTcpHeader header = ModbusTcpHeader.write(device, byClass.nextId(), (short) body.getLength());
            t.setHead(header);
            t.setBody(body);
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }

        return t;
    }
}
