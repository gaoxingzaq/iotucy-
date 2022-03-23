package com.iteaj.iot.modbus.server.rtu;

import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.message.DefaultMessageHead;
import com.iteaj.iot.modbus.server.tcp.ModbusTcpHeader;
import com.iteaj.iot.utils.ByteUtil;

/**
 * @see ModbusRtuBody
 * @see com.iteaj.iot.modbus.server.dtu.ModbusRtuForDtuMessage
 */
public class ModbusRtuHeader extends DefaultMessageHead {

    private byte unitId; // 单元标识 占1byte (从机地址)
    /**
     * ModbusRtu的协议使用同步获取, 所以MessageId是固定值
     */
    private static final String ModbusRtuMessageId = "IOT:ModbusRtuMessageId";

    protected ModbusRtuHeader() {
        this(null, null);
    }

    protected ModbusRtuHeader(String equipCode, ProtocolType type) {
        super(equipCode, ModbusRtuMessageId, type);
    }

    /**
     * 构建请求头报文头
     * @return
     */
    public static ModbusRtuHeader buildRequestHeader(byte unitId) {
        ModbusRtuHeader rtuHeader = new ModbusRtuHeader();
        rtuHeader.setUnitId(unitId);
        rtuHeader.setMessage(new byte[]{unitId});
        return rtuHeader;
    }

    /**
     *
     * @param equipCode
     * @param type
     * @return
     */
    public static ModbusRtuHeader buildRequestHeader(String equipCode, ProtocolType type) {
        return new ModbusRtuHeader(equipCode, type);
    }

    public static ModbusRtuHeader buildRequestHeader(byte[] message) {
        return buildResponseHeader(message);
    }

    public static ModbusRtuHeader buildResponseHeader(byte[] message) {
        ModbusRtuHeader header = new ModbusRtuHeader();

        header.unitId = ByteUtil.getByte(message, 0);
        header.setMessage(ByteUtil.subBytes(message, 0, 1));
        return header;
    }

    public static ModbusRtuHeader formModbusTcpHeader(ModbusTcpHeader head) {
        ModbusRtuHeader header = new ModbusRtuHeader();
        header.unitId = head.getUnitId();
        header.setMessage(new byte[]{header.unitId});
        return header;
    }

    public byte getUnitId() {
        return unitId;
    }

    public void setUnitId(byte unitId) {
        this.unitId = unitId;
    }

    @Override
    public String toString() {
        return "ModbusRtuHeader{" +
                "unitId=" + unitId +
                '}';
    }

}
