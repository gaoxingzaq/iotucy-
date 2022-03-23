package com.iteaj.iot.modbus;

import com.iteaj.iot.ProtocolException;

public class ModbusProtocolException extends ProtocolException {

    public ModbusProtocolException(Object protocolType) {
        super(protocolType);
    }

    public ModbusProtocolException(String message) {
        super(message);
    }

    public ModbusProtocolException(String message, Object protocolType) {
        super(message, protocolType);
    }

    public ModbusProtocolException(String message, Throwable cause) {
        super(message, cause);
    }

    public ModbusProtocolException(Throwable cause) {
        super(cause);
    }

    public ModbusProtocolException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
