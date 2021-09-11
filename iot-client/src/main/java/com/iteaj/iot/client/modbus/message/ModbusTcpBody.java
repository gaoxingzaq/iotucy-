package com.iteaj.iot.client.modbus.message;

import com.iteaj.iot.Message;
import com.iteaj.iot.client.modbus.ModbusCode;
import com.iteaj.iot.client.modbus.consts.ModbusBitStatus;
import com.iteaj.iot.client.modbus.consts.ModbusCoilStatus;
import com.iteaj.iot.client.modbus.consts.ModbusErrCode;
import com.iteaj.iot.utils.ByteUtil;

import java.util.ArrayList;
import java.util.List;

public class ModbusTcpBody implements Message.MessageBody {

    private short num; // 寄存器数量
    private short start; // 寄存器(开始)地址
    private byte[] content; // 读/写 内容
    private ModbusCode code; // 功能码

    private byte[] message; // 数据

    /**
     * 每个线圈(二进制位)的状态 0.OFF  1.ON
     */
    private List<ModbusBitStatus> statuses;

    /**
     * 错误码
     */
    private ModbusErrCode errCode;

    protected ModbusTcpBody() {}

    public ModbusTcpBody(ModbusCode code, short start, short num) {
        this.code = code;
        this.num = num;
        this.start = start;
    }

    public ModbusTcpBody(ModbusCode code, short start, byte[] content) {
        this.code = code;
        this.start = start;
        this.content = content;
    }

    public ModbusTcpBody(ModbusCode code, short start, short num, byte[] content) {
        this.code = code;
        this.num = num;
        this.start = start;
        this.content = content;
    }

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
     * 写多保存寄存器报文体
     * @param start
     * @param num
     * @param write
     * @return
     */
    public static ModbusTcpBody write0F(short start, short num, byte[] write) {
        ModbusTcpBody body = new ModbusTcpBody(ModbusCode.Write0F, start, num, write);

        body.message = new byte[1 + 2 + 2 + 1 + write.length]; // code(1) + start(2) + num(2) + length(1) + write(write.length)

        ByteUtil.addBytes(body.message, new byte[]{ModbusCode.Write0F.getCode()}, 0);
        ByteUtil.addBytes(body.message, ByteUtil.shortToBytes(start), 1);
        ByteUtil.addBytes(body.message, ByteUtil.shortToBytes(num), 3);

        // write长度
        ByteUtil.addBytes(body.message, new byte[]{(byte) write.length}, 5);
        // 写入的内容
        ByteUtil.addBytes(body.message, write, 6);
        return body;
    }

    /**
     * 写多保存寄存器报文体
     * @param start
     * @param num
     * @param write
     * @return
     */
    public static ModbusTcpBody write10(short start, short num, byte[] write) {
        ModbusTcpBody body = new ModbusTcpBody(ModbusCode.Write10, start, num, write);

        body.message = new byte[1 + 2 + 2 + 1 + write.length]; // code(1) + start(2) + num(2) + length(1) + write(write.length)

        ByteUtil.addBytes(body.message, new byte[]{ModbusCode.Write10.getCode()}, 0);
        ByteUtil.addBytes(body.message, ByteUtil.shortToBytes(start), 1);
        ByteUtil.addBytes(body.message, ByteUtil.shortToBytes(num), 3);

        // write长度
        ByteUtil.addBytes(body.message, new byte[]{(byte) write.length}, 5);
        // 写入的内容
        ByteUtil.addBytes(body.message, write, 6);
        return body;
    }

    /**
     * 写单个 保存寄存器/线圈 报文体
     * @param start
     * @param write
     * @return
     */
    public static ModbusTcpBody writeSingle(ModbusCode singleCode, short start, byte[] write) {
        ModbusTcpBody body = new ModbusTcpBody(singleCode, start, write);
        body.message = new byte[1 + 2 + write.length]; // code(1) + start(2) + write(write.length)

        ByteUtil.addBytes(body.message, new byte[]{singleCode.getCode()}, 0);
        ByteUtil.addBytes(body.message, ByteUtil.shortToBytes(start), 1);

        // 写入的内容
        ByteUtil.addBytes(body.message, write, 3);
        return body;
    }

    public static ModbusTcpBody buildResponseBody(byte[] message) {
        ModbusTcpBody body = new ModbusTcpBody();
        body.message = message;
        body.message = ByteUtil.subBytes(message, 7);

        int code = (ByteUtil.getByte(message, 7) & 0xFF);
        // 说明操作失败
        if(code > 0x80) {
            // 解析具体的错误信息
            code = code - 0x80;
            body.code = ModbusCode.INSTANCE((byte) code);
            body.errCode = ModbusErrCode.valueOf(message[message.length - 1]);
        } else {
            final byte length = ByteUtil.getByte(message, 8);
            if(length > 0) {
                body.code = ModbusCode.INSTANCE((byte) code);
                body.content = ByteUtil.subBytes(message, 9);

                /**
                 * 解析线圈点位状态
                 * @see ModbusCode#Read01
                 * @see ModbusCode#Read02
                 */
                if(code <= 2) {
                    body.statuses = new ArrayList<>();
                    buildBitStatus(body.content, body.statuses);
                }
            }
        }

        return body;
    }

    private static void buildBitStatus(byte[] bits, List<ModbusBitStatus> statuses) {
        for(byte item : bits) {
            for(byte i=0; i<8; i++) {
                final byte bit = ByteUtil.bitAtByte((byte) (item & 0xFF), i);
                statuses.add(bit == 0 ? ModbusBitStatus.OFF : ModbusBitStatus.ON);
            }
        }
    }

    public boolean isSuccess() {
        return this.errCode == null;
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

    public ModbusErrCode getErrCode() {
        return errCode;
    }

    public void setErrCode(ModbusErrCode errCode) {
        this.errCode = errCode;
    }

    @Override
    public String toString() {
        return ByteUtil.bytesToHex(this.message);
    }

    @Override
    public byte[] getMessage() {
        return this.message;
    }

    public List<ModbusBitStatus> getStatuses() {
        return statuses;
    }

    public ModbusTcpBody setStatuses(List<ModbusBitStatus> statuses) {
        this.statuses = statuses;
        return this;
    }
}
