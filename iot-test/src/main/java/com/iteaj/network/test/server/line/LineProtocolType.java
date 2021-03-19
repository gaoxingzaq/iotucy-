package com.iteaj.network.test.server.line;

import com.iteaj.network.ProtocolType;

public enum LineProtocolType implements ProtocolType {
    S, login, iostate, close, open, status, PVC_Info, PVC_get
    , remark,programme1,programme2, PVC_setup,PVC
    , handcontrol, warnning, limit;

    @Override
    public LineProtocolType getType() {
        return this;
    }

    @Override
    public String getDesc() {
        return null;
    }
}
