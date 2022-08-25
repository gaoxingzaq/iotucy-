package com.iteaj.iot.simulator.dtu;

import com.iteaj.iot.message.DefaultMessageHead;
import com.iteaj.iot.simulator.SimulatorClientMessage;
import com.iteaj.iot.simulator.SimulatorProtocol;
import com.iteaj.iot.simulator.SimulatorProtocolType;

/**
 * 模拟dtu协议
 */
public class SimulatorDtuProtocol extends SimulatorProtocol {

    protected SimulatorDtuProtocol(SimulatorClientMessage message) {
        this.requestMessage = message;
    }

    public SimulatorDtuProtocol(byte[] msg, SimulatorDtuConnectProperties properties) {
        DefaultMessageHead messageHead = new DefaultMessageHead(properties.getDeviceSn(), null, protocolType());
        messageHead.setMessage(msg);
        this.setClientKey(properties);
        this.requestMessage = new SimulatorClientMessage(messageHead);
    }

    @Override
    protected SimulatorClientMessage doBuildRequestMessage() {
        return this.requestMessage();
    }

    @Override
    public void doBuildResponseMessage(SimulatorClientMessage responseMessage) {

    }

    @Override
    public SimulatorProtocolType protocolType() {
        return SimulatorProtocolType.DTU;
    }

}
