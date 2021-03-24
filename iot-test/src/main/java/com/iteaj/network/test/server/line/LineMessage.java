package com.iteaj.network.test.server.line;

import com.iteaj.network.message.UnParseBodyMessage;
import com.iteaj.network.test.message.TMessageBody;
import com.iteaj.network.test.message.TMessageHead;

import java.io.IOException;

public class LineMessage extends UnParseBodyMessage {

    public LineMessage(byte[] message) {
        super(message);
    }

    public LineMessage(MessageHead head, MessageBody body) {
        super(head, body);
    }

    @Override
    public LineMessage build() throws IOException {
//        this.messageHead = new DeviceMessageHead();
//        this.messageBody = new DeviceMessageBody();
        return this;
    }

    @Override
    public TMessageHead getHead() {
        return (TMessageHead) super.getHead();
    }

    @Override
    public TMessageBody getBody() {
        return (TMessageBody) super.getBody();
    }
}
