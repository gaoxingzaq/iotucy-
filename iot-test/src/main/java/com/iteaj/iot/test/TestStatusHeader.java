package com.iteaj.iot.test;

import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.message.DefaultMessageHead;

import java.beans.Transient;

public class TestStatusHeader extends DefaultMessageHead {

    // 操作的接口
    private boolean result;
    // 设备的开关状态
    private TestStatus status;

    public TestStatusHeader(byte[] message) {
        super(message);
    }

    public TestStatusHeader(String equipCode, String messageId, ProtocolType type, TestStatus status) {
        super(equipCode, messageId, type);
        this.status = status;
    }

    @Override
    @Transient
    public byte[] getMessage() {
        return super.getMessage();
    }

    public TestStatus getStatus() {
        return status;
    }

    public void setStatus(TestStatus status) {
        this.status = status;
    }

    public boolean isResult() {
        return result;
    }

    public void setResult(boolean result) {
        this.result = result;
    }
}
