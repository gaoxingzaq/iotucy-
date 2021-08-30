package com.iteaj.network.test.client.fixed;

import com.iteaj.network.client.ClientMessage;
import com.iteaj.network.message.DefaultMessageHead;
import com.iteaj.network.test.TestProtocolType;
import com.iteaj.network.utils.ByteUtil;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 固定长度报文 56
 *    8         36        4       8
 * 设备编号 + messageId + type + 递增值
 */
public class FixedLengthClientMessage extends ClientMessage {

    private static AtomicLong inc = new AtomicLong(1);

    public FixedLengthClientMessage(byte[] message) {
        super(message);
    }

    public FixedLengthClientMessage(MessageHead head) {
        super(head);
    }

    public FixedLengthClientMessage(MessageHead head, MessageBody body) {
        super(head, body);
    }

    @Override
    protected MessageHead doBuild(byte[] message) {
        return null;
    }


    public static FixedLengthClientMessage buildHeart(String deviceSn) {
        return doBuild(deviceSn, 0l, TestProtocolType.Heart);
    }

    public static FixedLengthClientMessage build(String deviceSn, TestProtocolType protocolType) {
        return doBuild(deviceSn, inc.getAndIncrement(), protocolType);
    }

    protected static FixedLengthClientMessage doBuild(String deviceSn, long incVal, TestProtocolType protocolType) {
        String messageId = UUID.randomUUID().toString();
        DefaultMessageHead messageHead = new DefaultMessageHead(deviceSn, messageId, TestProtocolType.Heart);

        int ordinal = protocolType.ordinal();
        byte[] type = ByteUtil.intToBytes(ordinal); // 协议类型
        byte[] msgId = messageId.getBytes(StandardCharsets.UTF_8); // msgId
        byte[] inc = ByteUtil.longToBytes(incVal); // 递增值 心跳默认0
        byte[] bytes = deviceSn.getBytes(StandardCharsets.UTF_8); // 设备编号

        byte[] message = new byte[bytes.length + msgId.length + type.length + inc.length];

        ByteUtil.addBytes(message, bytes, 0);
        ByteUtil.addBytes(message, msgId, bytes.length);
        ByteUtil.addBytes(message, type, bytes.length + msgId.length);
        ByteUtil.addBytes(message, inc, bytes.length + msgId.length + type.length);

        messageHead.setMessage(message);
        return new FixedLengthClientMessage(messageHead);
    }
}
