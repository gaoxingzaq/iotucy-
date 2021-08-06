package com.iteaj.network.message;

import com.iteaj.network.AbstractMessage;
import com.iteaj.network.AbstractProtocol;
import io.netty.buffer.ByteBuf;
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
    public UnParseBodyMessage build() throws IOException {
        return (UnParseBodyMessage) super.build();
    }
}
