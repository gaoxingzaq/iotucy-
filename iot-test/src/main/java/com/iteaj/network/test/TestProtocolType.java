package com.iteaj.network.test;

import com.iteaj.network.ProtocolType;

public enum TestProtocolType implements ProtocolType {
    LineClientReq("LineBaseFrameDecoderClientReq"), LinePlatformReq("");

    private String desc;

    TestProtocolType(String desc) {
        this.desc = desc;
    }

    @Override
    public Enum getType() {
        return this;
    }

    @Override
    public String getDesc() {
        return null;
    }
}
