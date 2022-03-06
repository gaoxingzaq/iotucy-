package com.iteaj.iot.modbus;

public class ReadPayload extends Payload{

    private int start;

    public ReadPayload(byte[] payload, int start) {
        super(payload);
        this.start = start;
    }
}
