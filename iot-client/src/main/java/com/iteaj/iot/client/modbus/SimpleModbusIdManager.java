package com.iteaj.iot.client.modbus;

public class SimpleModbusIdManager implements ModbusIdManager {

    private Integer messageId = new Integer(1);

    @Override
    public synchronized short nextId() {
        int andIncrement = ++ messageId;
        if(andIncrement == 0xFFFF) {
            messageId = 1; // 从1开始
        }

        return (short) andIncrement;
    }
}
