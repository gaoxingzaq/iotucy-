package com.iteaj.network.test.client.line;

import com.iteaj.network.client.ClientMessage;
import com.iteaj.network.test.message.line.LineMessageHead;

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
