package com.iteaj.iot.modbus;

import com.iteaj.iot.utils.ByteUtil;

public class ReadPayload extends Payload{

    private int start;

    public ReadPayload(byte[] payload, int start) {
        super(payload);
        this.start = start;
    }

    public short readShort(int start) {
        validatorStartAddress(start);
        int offset = (start - this.start) * 2;
        return ByteUtil.bytesToShortOfReverse(this.getPayload(), offset);
    }


    public int readUShort(int start) {
        validatorStartAddress(start);
        int offset = (start - this.start) * 2;
        return ByteUtil.bytesToUShortOfReverse(this.getPayload(), offset);
    }

    public int readInt(int start) {
        validatorStartAddress(start);
        int offset = (start - this.start) * 2;
        return ByteUtil.bytesToIntOfReverse(this.getPayload(), offset);
    }

    public long readUInt(int start) {
        validatorStartAddress(start);
        int offset = (start - this.start) * 2;
        return ByteUtil.bytesToUIntOfReverse(this.getPayload(), offset);
    }

    public long readLong(int start) {
        validatorStartAddress(start);
        int offset = (start - this.start) * 2;
        return ByteUtil.bytesToLongOfReverse(this.getPayload(), offset);
    }

    @Override
    public float readFloat(int start) {
        validatorStartAddress(start);
        int offset = (start - this.start) * 2;
        return ByteUtil.bytesToFloatOfReverse(this.getPayload(), offset);
    }

    @Override
    public double readDouble(int start) {
        validatorStartAddress(start);
        int offset = (start - this.start) * 2;
        return ByteUtil.bytesToDoubleOfReverse(this.getPayload(), offset);
    }

    private void validatorStartAddress(int start) {
        if(start < this.start) {
            throw new IllegalArgumentException("读取的寄存器地址不能小于["+this.start+"]");
        }
    }
}
