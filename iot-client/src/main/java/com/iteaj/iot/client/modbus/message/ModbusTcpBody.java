package com.iteaj.iot.client.modbus.message;

import com.iteaj.iot.Message;
import com.iteaj.iot.client.modbus.ModbusCode;
import com.iteaj.iot.utils.ByteUtil;

public class ModbusTcpBody implements Message.MessageBody {

    private ModbusCode code; // 功能码
    private short num; // 寄存器数量
    private short start; // 寄存器(开始)地址

    private byte[] content; // 读/写 内容

    private byte[] message; // 数据

    protected ModbusTcpBody() {}

    /**
     * 构建读请求报文体
     * @param num 读寄存器数量
     * @param start 寄存器地址(从哪儿开始读)
     * @return
     */
    public static ModbusTcpBody read(ModbusCode code, short start, short num) {
        ModbusTcpBody modbusTcpBody = new ModbusTcpBody();
        modbusTcpBody.num = num;
        modbusTcpBody.code = code;
        modbusTcpBody.start = start;

        modbusTcpBody.message = new byte[5]; // code(1) + start(2) + num(2)
        ByteUtil.addBytes(modbusTcpBody.message, new byte[]{code.getCode()}, 0);
        ByteUtil.addBytes(modbusTcpBody.message, ByteUtil.shortToBytes(start), 1);
        ByteUtil.addBytes(modbusTcpBody.message, ByteUtil.shortToBytes(num), 3);
        return modbusTcpBody;
    }

    /**
     * 构建写寄存器报文体
     * @param start
     * @param num
     * @param write
     * @return
     */
    public static ModbusTcpBody write(ModbusCode code, short start, short num, byte[] write) {
        ModbusTcpBody body = new ModbusTcpBody();
        body.num = num;
        body.code = code;
        body.start = start;
        body.content = write;
        body.message = new byte[1 + 2 + 2 + 2 + write.length]; // code(1) + start(2) + num(2) + length(2) + write(write.length)

        ByteUtil.addBytes(body.message, new byte[]{code.getCode()}, 0);
        ByteUtil.addBytes(body.message, ByteUtil.shortToBytes(start), 1);
        ByteUtil.addBytes(body.message, ByteUtil.shortToBytes(num), 3);

        // write长度
        ByteUtil.addBytes(body.message, ByteUtil.shortToBytes((short) write.length), 5);
        // 写入的内容
        ByteUtil.addBytes(body.message, write, 7);
        return body;
    }

    public static ModbusTcpBody buildResponseBody(byte[] message) {
        ModbusTcpBody body = new ModbusTcpBody();
        body.message = message;
        body.message = ByteUtil.subBytes(message, 7);

        final byte code = ByteUtil.getByte(message, 7);
        body.code = ModbusCode.INSTANCE(code);

        final byte length = ByteUtil.getByte(message, 8);

        if(length > 0) {
            body.content = ByteUtil.subBytes(message, 9);
        }

        return body;
    }

    public short getStart() {
        return start;
    }

    public void setStart(short start) {
        this.start = start;
    }

    public void setMessage(byte[] message) {
        this.message = message;
    }

    public short getNum() {
        return num;
    }

    public void setNum(short num) {
        this.num = num;
    }

    public byte[] getContent() {
        return content;
    }

    public void setContent(byte[] content) {
        this.content = content;
    }

    public ModbusCode getCode() {
        return code;
    }

    public void setCode(ModbusCode code) {
        this.code = code;
    }

    @Override
    public String toString() {
        return ByteUtil.bytesToHex(this.message);
    }

    @Override
    public byte[] getMessage() {
        return this.message;
    }
}
