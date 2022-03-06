package com.iteaj.iot.modbus;

public class Payload {

    private byte[] payload;

    public Payload(byte[] payload) {
        this.payload = payload;
    }

    public byte[] getPayload() {
        return payload;
    }

    public void setPayload(byte[] payload) {
        this.payload = payload;
    }
}
