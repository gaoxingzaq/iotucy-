package com.iteaj.network.test.message.line;

import com.iteaj.network.test.message.TMessageBody;

public class LineMessageBody extends TMessageBody {
    protected LineMessageBody(byte[] message) {
        super(message);
    }

    public static LineMessageBody build() {
        return new LineMessageBody("\n".getBytes());
    }
}
