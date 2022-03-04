package com.iteaj.iot.modbus;

import com.iteaj.iot.utils.ByteUtil;

public class ReadPayload {

    private byte[] payload;

    public ReadPayload(byte[] payload) {
        this.payload = payload;
    }

    public byte getByte(int start) {
        return 0;
    }

    public int getInt(int start) {
        return ByteUtil.bytesToInt(this.payload, start);
    }
}
