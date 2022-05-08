package com.iteaj.iot.handle.proxy;

import com.iteaj.iot.ProtocolHandle;

public abstract class ProtocolProxyHandle implements ProtocolHandle {

    private ProtocolHandle target;

    public abstract boolean match(ProtocolHandle target);


    public ProtocolHandle getTarget() {
        return target;
    }
}
