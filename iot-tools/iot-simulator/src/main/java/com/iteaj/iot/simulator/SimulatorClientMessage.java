package com.iteaj.iot.simulator;

import com.iteaj.iot.client.ClientMessage;

public class SimulatorClientMessage extends ClientMessage {

    public SimulatorClientMessage(byte[] message) {
        super(message);
    }

    public SimulatorClientMessage(MessageHead head) {
        super(head);
    }

    public SimulatorClientMessage(MessageHead head, MessageBody body) {
        super(head, body);
    }

    @Override
    protected MessageHead doBuild(byte[] message) {
        return null;
    }
}
