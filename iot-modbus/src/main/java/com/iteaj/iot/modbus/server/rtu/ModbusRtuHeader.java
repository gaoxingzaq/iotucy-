package com.iteaj.iot.modbus.server.rtu;

import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.message.DefaultMessageHead;
import com.iteaj.iot.utils.ByteUtil;

/**
 * @see ModbusRtuBody
 * @see com.iteaj.iot.modbus.server.dtu.ModbusRtuForDtuMessage
 */
public class ModbusRtuHeader extends DefaultMessageHead {

    private byte unitId; // 单元标识 占1byte (从机地址)

    protected ModbusRtuHeader() {
        this(null, null, null);
    }

    protected ModbusRtuHeader(String equipCode, String messageId, ProtocolType type) {
        super(equipCode, messageId, type);
    }

    public ModbusRtuHeader buildMessageId() {
        this.setMessageId(this.getEquipCode());
        return this;
    }

    /**
     * 构建请求头报文头
     * @return
     */
    public static ModbusRtuHeader buildRequestHeader(byte unitId) {
        return new ModbusRtuHeader();
    }

    /**
     *
     * @param equipCode
     * @param messageId
     * @param type
     * @return
     */
    public static ModbusRtuHeader buildRequestHeader(String equipCode, String messageId, ProtocolType type) {
        return new ModbusRtuHeader(equipCode, messageId, type);
    }

    public static ModbusRtuHeader buildResponseHeader(byte[] message) {
        ModbusRtuHeader header = new ModbusRtuHeader();

        header.unitId = ByteUtil.getByte(message, 6);

        header.setMessage(ByteUtil.subBytes(message, 0, 7));
        return header;
    }


    @Override
    public String toString() {
        return "ModbusTcpHeader{" +
                "unitId=" + unitId +
                '}';
    }

}
