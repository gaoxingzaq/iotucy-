package com.iteaj.network.test;

import com.iteaj.network.ProtocolType;

public enum DireType implements ProtocolType {
    DReq("设备请求平台"), DRes("设备响应平台"),
    PReq("平台请求客户端"), PRes("平台响应客户端")
    ;

    private String desc;

    DireType(String desc) {
        this.desc = desc;
    }

    @Override
    public Enum getType() {
        return this;
    }

    @Override
    public String getDesc() {
        return this.desc;
    }
}
