package com.iteaj.iot.simulator;

import com.iteaj.iot.client.ClientConnectProperties;
import com.iteaj.iot.consts.MessageFormat;

/**
 * 模拟器连接配置
 */
public abstract class SimulatorConnectProperties extends ClientConnectProperties {

    private MessageFormat format;

    public SimulatorConnectProperties(String remoteHost, Integer remotePort, String connectKey) {
        super(remoteHost, remotePort, connectKey);
        this.format = MessageFormat.Ascii;
    }

    public MessageFormat getFormat() {
        return format;
    }

    public SimulatorConnectProperties setFormat(MessageFormat format) {
        this.format = format; return this;
    }
}
