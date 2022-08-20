package com.iteaj.iot.serial;

import com.iteaj.iot.client.ClientConnectProperties;

public class SerialConnectProperties extends ClientConnectProperties {

    private int safetySleepTime;
    private int sendDeviceQueueSize;
    private int receiveDeviceQueueSize;

    public SerialConnectProperties(String com) {
        this(com, 0);
    }

    public SerialConnectProperties(String com, int safetySleepTime) {
        this(com, safetySleepTime, 4096, 4096);
    }

    public SerialConnectProperties(String com, int safetySleepTime, int sendDeviceQueueSize, int receiveDeviceQueueSize) {
        super(com, 0, com);
        this.safetySleepTime = safetySleepTime;
        this.sendDeviceQueueSize = sendDeviceQueueSize;
        this.receiveDeviceQueueSize = receiveDeviceQueueSize;
    }

    @Override
    public String toString() {
        return this.connectKey();
    }

    public int getSafetySleepTime() {
        return safetySleepTime;
    }

    public int getSendDeviceQueueSize() {
        return sendDeviceQueueSize;
    }

    public int getReceiveDeviceQueueSize() {
        return receiveDeviceQueueSize;
    }
}
