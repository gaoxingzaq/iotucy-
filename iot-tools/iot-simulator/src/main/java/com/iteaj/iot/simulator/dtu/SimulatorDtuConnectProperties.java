package com.iteaj.iot.simulator.dtu;

import com.iteaj.iot.simulator.SimulatorConnectProperties;

/**
 * dtu连接配置信息
 */
public class SimulatorDtuConnectProperties extends SimulatorConnectProperties {

    /**
     * 是否发送心跳包
     */
    private boolean heartbeat;

    /**
     * 心跳间隔
     */
    private int interval;

    /**
     * 心跳包
     */
    private String heartbeatMsg;

    public SimulatorDtuConnectProperties(String remoteHost, Integer remotePort, String connectKey) {
        super(remoteHost, remotePort, connectKey);
    }

}
