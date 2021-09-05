package com.iteaj.iot.message;

import com.iteaj.iot.AbstractMessage;
import com.iteaj.iot.ProtocolException;
import org.springframework.lang.NonNull;

import java.io.IOException;

/**
 * 未解析报文体
 */
public abstract class UnParseBodyMessage extends AbstractMessage {

    public UnParseBodyMessage(byte[] message) {
        super(message);
    }

    public UnParseBodyMessage(@NonNull MessageHead head) {
        this(head, VOID_MESSAGE_BODY);
    }

    public UnParseBodyMessage(@NonNull MessageHead head, @NonNull MessageBody body) {
        super(head, body);
    }

    @Override
    public UnParseBodyMessage build() {
        return (UnParseBodyMessage) super.build();
    }
}
