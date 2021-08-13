package com.iteaj.network.test.client;

import com.iteaj.network.client.ClientMessage;

public abstract class ClientTestMessage extends ClientMessage {

    public ClientTestMessage(byte[] message) {
        super(message);
    }

    public ClientTestMessage(MessageHead head) {
        super(head);
    }

    public ClientTestMessage(MessageHead head, MessageBody body) {
        super(head, body);
    }
}
