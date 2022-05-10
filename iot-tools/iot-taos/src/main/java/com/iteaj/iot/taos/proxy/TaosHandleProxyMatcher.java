package com.iteaj.iot.taos.proxy;

import com.iteaj.iot.handle.proxy.ProtocolHandleInvocationHandler;
import com.iteaj.iot.handle.proxy.ProtocolHandleProxy;
import com.iteaj.iot.handle.proxy.ProtocolHandleProxyMatcher;
import com.iteaj.iot.taos.TaosHandle;
import com.iteaj.iot.taos.TaosSqlManager;

public class TaosHandleProxyMatcher implements ProtocolHandleProxyMatcher {

    private final TaosSqlManager taosSqlManager;

    public TaosHandleProxyMatcher(TaosSqlManager taosSqlManager) {
        this.taosSqlManager = taosSqlManager;
    }

    @Override
    public boolean matcher(Object target) {
        return target instanceof TaosHandle;
    }

    @Override
    public ProtocolHandleInvocationHandler invocationHandler(Object target) {
        return new ProtocolHandleInvocationHandler(target) {

            @Override
            protected Class<? extends ProtocolHandleProxy> getProxyClass() {
                return TaosHandle.class;
            }

            @Override
            protected Object proxyHandle(Object value, Object proxy) {
                taosSqlManager.execute(value, getTarget());
                return value;
            }

            @Override
            public TaosHandle getTarget() {
                return (TaosHandle) super.getTarget();
            }
        };
    }

    @Override
    public int getOrder() {
        return 8000;
    }

    public TaosSqlManager getTaosSqlManager() {
        return taosSqlManager;
    }
}
