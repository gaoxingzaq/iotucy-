package com.iteaj.iot.simulator.dtu;

import com.iteaj.iot.simulator.SimulatorConnectProperties;

/**
 * dtu连接配置信息
 */
public class SimulatorDtuConnectProperties extends SimulatorConnectProperties {

    /**
     * 心跳间隔(秒)
     */
    private int interval;

    /**
     * 是否发送心跳包
     */
    private boolean heartbeat;

    /**
     * 是否发送注册包
     */
    private boolean register;

    /**
     * 心跳包
     */
    private String heartbeatMsg;

    /**
     * 设备编号(注册包)
     */
    private String deviceSn;

    public SimulatorDtuConnectProperties(String remoteHost, Integer remotePort, String connectKey) {
        super(remoteHost, remotePort, connectKey);
    }

    public boolean isHeartbeat() {
        return heartbeat;
    }

    public void setHeartbeat(boolean heartbeat) {
        this.heartbeat = heartbeat;
    }

    public int getInterval() {
        return interval;
    }

    public void setInterval(int interval) {
        this.interval = interval;
    }

    public String getHeartbeatMsg() {
        return heartbeatMsg;
    }

    public void setHeartbeatMsg(String heartbeatMsg) {
        this.heartbeatMsg = heartbeatMsg;
    }

    public boolean isRegister() {
        return register;
    }

    public void setRegister(boolean register) {
        this.register = register;
    }

    public String getDeviceSn() {
        return deviceSn;
    }

    public void setDeviceSn(String deviceSn) {
        this.deviceSn = deviceSn;
    }
}
