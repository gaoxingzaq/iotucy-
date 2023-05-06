package com.iteaj.iot.server;

import com.iteaj.iot.*;
import com.iteaj.iot.business.ProtocolHandleFactory;
import com.iteaj.iot.consts.ExecStatus;
import com.iteaj.iot.server.protocol.ServerInitiativeProtocol;

import java.util.List;
import java.util.concurrent.Executor;

/**
 * <p>用来管理{@link ProtocolPreservable#relationKey()}与{@link Protocol}的映射关系</p>
 * 在报文超时后会自动剔除超时的协议
 * Create Date By 2017-09-17
 * @author iteaj
 * @since 1.7
 */
public class ServerTimeoutProtocolManager extends AbstractProtocolTimeoutManager {

    private ProtocolHandleFactory businessFactory;

    public ServerTimeoutProtocolManager(ProtocolHandleFactory businessFactory
            , List<ProtocolTimeoutStorage> timeoutStorages) {
        super(timeoutStorages);
        this.businessFactory = businessFactory;
    }

    public ServerTimeoutProtocolManager(ProtocolHandleFactory businessFactory
            , List<ProtocolTimeoutStorage> timeoutStorages, Executor executor) {
        super(timeoutStorages, executor);
        this.businessFactory = businessFactory;
    }

    protected String protocolRemoveHandle(Protocol protocol) {
        if(protocol instanceof ServerInitiativeProtocol) {
           try {
               ((ServerInitiativeProtocol<?>) protocol).setExecStatus(ExecStatus.timeout);

               return protocol.getEquipCode();
           } finally {
               // 同步请求则释放锁 由调用线程继续执行业务
               if(((ServerInitiativeProtocol<?>) protocol).isSyncRequest()) {
                   ((ServerInitiativeProtocol<?>) protocol).releaseLock();
               } else {
                   // 异步请求使用工作线程执行业务
                   IotThreadManager.instance().getExecutorService().execute(() -> {
                       // 执行业务
                       ((ServerInitiativeProtocol<?>) protocol).exec(this.businessFactory);
                   });
               }
           }
        }

        return null;
    }
}
