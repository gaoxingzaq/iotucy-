package com.iteaj.network.test.message.line;

import com.alibaba.fastjson.JSONObject;
import com.iteaj.network.test.TestProtocolType;
import com.iteaj.network.test.message.TMessageBody;
import com.iteaj.network.test.message.TMessageHead;
import com.iteaj.network.test.message.TestMessage;
import com.iteaj.network.utils.ByteUtil;

/**
 * 基于换行符的测试报文实体
 */
public class LineMessage extends TestMessage {

    public LineMessage(byte[] message) {
        super(message);
    }

    public LineMessage(LineMessageHead head, LineMessageBody body) {
        super(head, body);
    }

    @Override
    protected LineMessageHead doBuild(byte[] message) {
        return LineMessageHead.build(message);
    }

    @Override
    public LineMessageHead getHead() {
        return (LineMessageHead) super.getHead();
    }

    @Override
    public LineMessageBody getBody() {
        return (LineMessageBody) super.getBody();
    }
}
