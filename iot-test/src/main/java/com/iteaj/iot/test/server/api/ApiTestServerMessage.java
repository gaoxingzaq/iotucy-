package com.iteaj.iot.test.server.api;

import com.iteaj.iot.message.DefaultMessageHead;
import com.iteaj.iot.server.ServerMessage;

public class ApiTestServerMessage extends ServerMessage {

    public ApiTestServerMessage(byte[] message) {
        super(message);
    }

    public ApiTestServerMessage(MessageHead head) {
        super(head);
    }

    public ApiTestServerMessage(MessageHead head, MessageBody body) {
        super(head, body);
    }

    @Override
    protected MessageHead doBuild(byte[] message) {
        String msg = new String(message);
        String deviceSn = msg.split(":")[2];
        return new DefaultMessageHead(deviceSn, null, message);
    }
}
