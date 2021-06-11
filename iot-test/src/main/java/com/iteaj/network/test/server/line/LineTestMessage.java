package com.iteaj.network.test.server.line;

import com.iteaj.network.test.message.TMessageBody;
import com.iteaj.network.test.message.TMessageHead;
import com.iteaj.network.test.message.TestMessage;

import java.util.Map;

public class LineTestMessage extends TestMessage {

    private Map<String, Object> content;

    public LineTestMessage(byte[] message) {
        super(message);
    }

    public LineTestMessage(TMessageHead head, TMessageBody body) {
        super(head, body);
    }

    @Override
    protected void doBuild(byte[] message) {

    }

}
