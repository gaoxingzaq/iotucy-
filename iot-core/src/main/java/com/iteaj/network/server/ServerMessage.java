package com.iteaj.network.server;

import com.iteaj.network.message.UnParseBodyMessage;
import com.iteaj.network.utils.ByteUtil;

/**
 * create time: 2021/8/8
 *
 * @author iteaj
 * @since 1.0
 */
public abstract class ServerMessage extends UnParseBodyMessage {

    public ServerMessage(byte[] message) {
        super(message);
    }

    public ServerMessage(MessageHead head) {
        super(head);
    }

    public ServerMessage(MessageHead head, MessageBody body) {
        super(head, body);
    }

    @Override
    public String toString() {
        return "ServerMessage{" +
                "message=" + message != null ? ByteUtil.bytesToHex(message) : "null" +
                '}';
    }
}
