package com.iteaj.network.test.server.fixed;

import com.iteaj.network.message.DefaultMessageHead;
import com.iteaj.network.server.ServerMessage;
import com.iteaj.network.test.MessageCreator;
import com.iteaj.network.test.TestProtocolType;
import com.iteaj.network.utils.ByteUtil;

/**
 * 固定长度报文 28
 *    8         8        4       8
 * 设备编号 + messageId + type + 递增值
 */
public class FixedLengthServerMessage extends ServerMessage {

    public FixedLengthServerMessage(byte[] message) {
        super(message);
    }

    public FixedLengthServerMessage(MessageHead head) {
        super(head);
    }

    public FixedLengthServerMessage(MessageHead head, MessageBody body) {
        super(head, body);
    }

    @Override
    protected MessageHead doBuild(byte[] message) {
        return MessageCreator.buildFixedMessageHead(message);
    }
}
