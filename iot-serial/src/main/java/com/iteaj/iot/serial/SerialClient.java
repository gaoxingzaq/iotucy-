package com.iteaj.iot.serial;

import com.fazecast.jSerialComm.SerialPort;
import com.iteaj.iot.client.ClientComponent;
import com.iteaj.iot.client.IotClient;

import java.util.function.Consumer;

public class SerialClient implements IotClient<Object> {

    private SerialPort serialPort;
    private SerialComponent serialComponent;
    private SerialConnectProperties connectProperties;

    public SerialClient(SerialComponent serialComponent, SerialConnectProperties connectProperties) {
        this.serialComponent = serialComponent;
        this.connectProperties = connectProperties;
    }

    public boolean isOpen() {
        return this.serialPort.isOpen();
    }

    @Override
    public int getPort() {
        throw new UnsupportedOperationException("不支持的操作");
    }

    @Override
    public String getHost() {
        return this.connectProperties.getHost();
    }

    @Override
    public void init(Object arg) {
        this.serialPort = SerialPort.getCommPort(this.connectProperties.connectKey());
    }

    @Override
    public Boolean connect(Consumer<?> consumer, long timeout) {
        return this.serialPort.openPort(this.connectProperties.getSafetySleepTime()
                , this.connectProperties.getSendDeviceQueueSize()
                , this.connectProperties.getReceiveDeviceQueueSize());
    }

    @Override
    public Boolean disconnect(boolean remove) {
        return this.serialPort.closePort();
    }

    @Override
    public ClientComponent getClientComponent() {
        return this.serialComponent;
    }

    public SerialPort getSerialPort() {
        return serialPort;
    }

    public SerialConnectProperties getConnectProperties() {
        return connectProperties;
    }
}
