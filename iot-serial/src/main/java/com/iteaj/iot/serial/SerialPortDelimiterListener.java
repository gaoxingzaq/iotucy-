package com.iteaj.iot.serial;

import com.fazecast.jSerialComm.SerialPort;
import com.fazecast.jSerialComm.SerialPortEvent;
import com.fazecast.jSerialComm.SerialPortMessageListener;
import com.iteaj.iot.ProtocolHandle;

public class SerialPortDelimiterListener implements SerialPortMessageListener {

    private byte[] delimiter;
    private SerialConnectProperties properties;
    private ProtocolHandle<SerialEventProtocol> handle;

    public SerialPortDelimiterListener(byte[] delimiter, SerialConnectProperties properties, SerialEventProtocolHandle handle) {
        this.handle = handle;
        this.delimiter = delimiter;
        this.properties = properties;
    }

    @Override
    public byte[] getMessageDelimiter() {
        return this.delimiter;
    }

    @Override
    public boolean delimiterIndicatesEndOfMessage() {
        return false;
    }

    @Override
    public int getListeningEvents() {
        return SerialPort.LISTENING_EVENT_DATA_RECEIVED | SerialPort.LISTENING_EVENT_DATA_AVAILABLE;
    }

    @Override
    public void serialEvent(SerialPortEvent event) {
        this.handle.handle(new SerialEventProtocol(event, properties));
    }
}
