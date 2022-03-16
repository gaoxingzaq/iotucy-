package com.iteaj.iot.test.client.data;

import com.iteaj.iot.client.ClientMessage;

/**
 * 测试数据采集如：redis和Taos数据库适配功能
 */
public class DataCollectClientMessage extends ClientMessage {

    public DataCollectClientMessage(byte[] message) {
        super(message);
    }

    public DataCollectClientMessage(MessageHead head) {
        super(head);
    }

    public DataCollectClientMessage(MessageHead head, MessageBody body) {
        super(head, body);
    }

    @Override
    protected MessageHead doBuild(byte[] message) {
        return null;
    }
}
