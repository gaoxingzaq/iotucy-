package com.iteaj.iot.serial;

import com.fazecast.jSerialComm.SerialPortEvent;
import com.iteaj.iot.AbstractProtocol;

public class SerialEventProtocol extends AbstractProtocol<SerialMessage> {

    private SerialPortEvent event;
    private SerialConnectProperties connectProperties;

    protected SerialEventProtocol(SerialPortEvent event, SerialConnectProperties connectProperties) {
        this.event = event;
        this.connectProperties = connectProperties;
    }

    @Override
    public AbstractProtocol buildRequestMessage() {
        throw new UnsupportedOperationException("不支持的操作");
    }

    @Override
    public AbstractProtocol buildResponseMessage() {
        throw new UnsupportedOperationException("不支持的操作");
    }

    @Override
    public SerialProtocolType protocolType() {
        return SerialProtocolType.Event;
    }

    public SerialPortEvent getEvent() {
        return event;
    }

    public SerialConnectProperties getConnectProperties() {
        return connectProperties;
    }
}
