package com.iteaj.iot.tools.db.rdbms;

import com.iteaj.iot.handle.proxy.ProtocolHandleProxy;
import com.iteaj.iot.tools.db.DBManager;
import com.iteaj.iot.tools.db.DBProtocolHandleProxyMatcher;

public class RdbmsProtocolHandleProxyMatcher implements DBProtocolHandleProxyMatcher {

    private final RdbmsManager rdbmsManager;

    public RdbmsProtocolHandleProxyMatcher(RdbmsManager rdbmsManager) {
        this.rdbmsManager = rdbmsManager;
    }


    @Override
    public boolean matcher(Object target) {
        return target instanceof RdbmsHandle;
    }

    @Override
    public DBManager getDbManager() {
        return rdbmsManager;
    }

    @Override
    public Class<? extends ProtocolHandleProxy> getProxyClass() {
        return RdbmsHandle.class;
    }
}
