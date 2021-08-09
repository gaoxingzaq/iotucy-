package com.iteaj.iot.client;

import com.iteaj.iot.client.json.AppClientProtocol;
import com.iteaj.iot.client.protocol.ClientInitiativeProtocol;
import com.iteaj.network.AbstractProtocol;
import com.iteaj.network.AbstractProtocolTimeoutManager;
import com.iteaj.network.Protocol;
import com.iteaj.network.ProtocolTimeoutStorage;
import com.iteaj.network.consts.ExecStatus;

import java.util.List;
import java.util.concurrent.Executor;

/**
 * 用来管理{@link ClientInitiativeProtocol#relationKey()}
 */
public class ClientProtocolTimeoutManager extends AbstractProtocolTimeoutManager {

    public ClientProtocolTimeoutManager(List<ProtocolTimeoutStorage> timeoutStorages) {
        super(timeoutStorages);
    }

    public ClientProtocolTimeoutManager(List<ProtocolTimeoutStorage> timeoutStorages, Executor executor) {
        super(timeoutStorages, executor);
    }

    @Override
    protected String protocolRemoveHandle(Protocol protocol) {
        try {
            if(protocol instanceof ClientInitiativeProtocol) {
                ((ClientInitiativeProtocol<?>) protocol).setExecStatus(ExecStatus.timeout);
                ((ClientInitiativeProtocol) protocol).buildResponseMessage();

                if(protocol instanceof AppClientProtocol) {
                    ((AppClientProtocol) protocol).setReason("服务端响应超时("+((AppClientProtocol) protocol).getTimeout()+"s)");
                }

                return protocol.getEquipCode();
            }

            return null;
        } finally {

            // 释放锁
            if(protocol instanceof ClientInitiativeProtocol) {
                ((ClientInitiativeProtocol) protocol).releaseLock();
            }
        }
    }
}
