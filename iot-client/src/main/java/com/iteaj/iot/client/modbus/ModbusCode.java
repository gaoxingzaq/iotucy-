package com.iteaj.iot.client.modbus;

/**
 * modbus 功能码
 */
public enum ModbusCode {
    Read01((byte) 0x01), // 读线圈
    Read02((byte) 0x02), // 读离散量输入
    Read03((byte) 0x03), // 读保持寄存器
    Read04((byte) 0x04), // 读输入寄存器

    Write05((byte) 0x05), // 写单个线圈
    Write06((byte) 0x06), // 写单个保持寄存器
    Write0F((byte) 0x0F), // 写多个线圈
    Write10((byte) 0x10) // 写多个保持寄存器
    ;

    private byte code;

    ModbusCode(byte code) {
        this.code = code;
    }

    public byte getCode() {
        return code;
    }

    public static ModbusCode INSTANCE(byte code) {
        switch (code) {
            case 0x01: return Read01;
            case 0x02: return Read02;
            case 0x03: return Read03;
            case 0x04: return Read04;

            case 0x05: return Write05;
            case 0x06: return Write06;
            case 0x0F: return Write0F;
            case 0x10: return Write10;

            default: throw new IllegalStateException("不存在功能码["+code+"]");
        }
    }
}
