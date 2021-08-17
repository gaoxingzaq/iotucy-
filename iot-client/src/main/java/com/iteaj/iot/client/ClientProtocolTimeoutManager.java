package com.iteaj.iot.client;

import com.iteaj.iot.client.proxy.ProxyClientProtocol;
import com.iteaj.iot.client.protocol.ClientInitiativeProtocol;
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
                // 此协议超时已经超时了
                ((ClientInitiativeProtocol<?>) protocol).setExecStatus(ExecStatus.timeout);

                if(protocol instanceof ProxyClientProtocol) {
                    ((ProxyClientProtocol) protocol).setReason("服务端响应超时("+((ProxyClientProtocol) protocol).getTimeout()+"ms)");
                }

                return protocol.getEquipCode();
            }

            return null;
        } finally {

            if(protocol instanceof ClientInitiativeProtocol) {
                ((ClientInitiativeProtocol<?>) protocol).releaseLock(); // 释放锁
                // 执行业务
                ((ClientInitiativeProtocol<?>) protocol).exec(IotClientBootstrap.businessFactory);
            }
        }
    }
}
