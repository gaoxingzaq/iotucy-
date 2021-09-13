package com.iteaj.iot.gateway;

import com.iteaj.iot.ProtocolType;

public enum GatewayProtocolType implements ProtocolType {
    ProxyToTarget("代理服务器透传到目标服务器"),
    TargetToProxy("目标服务器响应代理服务器")
    ;

    private String desc;

    GatewayProtocolType(String desc) {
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
