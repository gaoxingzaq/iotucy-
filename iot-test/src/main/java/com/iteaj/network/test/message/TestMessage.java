package com.iteaj.network.test.message;

import com.iteaj.network.message.UnParseBodyMessage;

import java.util.Map;

public abstract class TestMessage extends UnParseBodyMessage {

    public TestMessage(byte[] message) {
        super(message);
    }

    public TestMessage(TMessageHead head) {
        super(head);
    }

    public TestMessage(TMessageHead head, TMessageBody body) {
        super(head, body);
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
