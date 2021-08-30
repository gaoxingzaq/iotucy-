package com.iteaj.network.test.server.fixed;

import com.iteaj.network.message.DefaultMessageHead;
import com.iteaj.network.server.ServerMessage;
import com.iteaj.network.test.TestProtocolType;
import com.iteaj.network.utils.ByteUtil;

/**
 * 固定长度报文 52
 *    8         36        4       4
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
        String deviceSn = ByteUtil.bytesToString(message, 0, 8);
        String messageId = ByteUtil.bytesToString(message, 8, 44);
        int type = ByteUtil.bytesToInt(message, 44);

        TestProtocolType protocolType = null;
        switch (type) {
            case 0: protocolType = TestProtocolType.PIReq; break;
            case 1: protocolType = TestProtocolType.CIReq; break;
            case 2: protocolType = TestProtocolType.Heart; break;
        }

        return new DefaultMessageHead(deviceSn, messageId, protocolType);
    }
}
