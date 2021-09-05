package com.iteaj.iot.test.client.line;

import com.iteaj.iot.client.ClientMessage;
import com.iteaj.iot.test.message.line.LineMessageHead;

public class LineClientMessage extends ClientMessage {

    public LineClientMessage(byte[] message) {
        super(message);
    }

    public LineClientMessage(MessageHead head, MessageBody body) {
        super(head, body);
    }

    @Override
    protected MessageHead doBuild(byte[] message) {
        return LineMessageHead.build(message);
    }
}
