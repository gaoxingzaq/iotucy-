package com.iteaj.iot.client;

import com.iteaj.iot.client.tcp.TcpClientProtocol;
import com.iteaj.network.client.TcpClientHandle;
import com.iteaj.network.consts.ExecStatus;

public abstract class ClientProtocolService<T extends TcpClientProtocol> implements TcpClientHandle<T> {

    @Override
    public Object handle(T protocol) {
        if(protocol.getExecStatus() == ExecStatus.success) {
            return doSuccess(protocol);
        } else {
            return doFail(protocol, protocol.getExecStatus());
        }
    }

    protected Object doFail(T protocol, ExecStatus status) {
        return null;
    }

    protected abstract Object doSuccess(T protocol);

}
