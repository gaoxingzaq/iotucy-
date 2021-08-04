package com.iteaj.iot.client;

import com.iteaj.network.FrameworkComponent;
import com.iteaj.network.IotProtocolFactory;
import com.iteaj.network.ProtocolFactory;
import com.iteaj.network.ProtocolTimeoutStorage;
import com.iteaj.network.client.ClientMessage;
import org.springframework.beans.factory.InitializingBean;

public abstract class ClientComponent implements FrameworkComponent, InitializingBean {

    /**
     * 短线重连时间(秒)
     * 如果值<=0, 则不进行重连
     * @see com.iteaj.iot.client.handle.ClientProtocolHandle
     */
    private long reconnectTime = 60;

    private IotNettyClient nettyClient;
    private IotProtocolFactory protocolFactory;
    private ProtocolTimeoutStorage timeoutStorage;

    public ClientComponent() { }

    public ClientComponent(long reconnectTime) {
        this.reconnectTime = reconnectTime;
    }

    public IotNettyClient nettyClient() {
        if(nettyClient != null)
            return nettyClient;

        return this.nettyClient = createNettyClient();
    }

    protected abstract IotNettyClient createNettyClient();

    @Override
    public IotProtocolFactory protocolFactory() {
        if(null != protocolFactory)
            return protocolFactory;

        this.protocolFactory = createProtocolFactory();
        if(this.protocolFactory instanceof ProtocolFactory) {
            ((ProtocolFactory<?>) this.protocolFactory).setDelegation(protocolTimeoutStorage());
        }

        return this.protocolFactory;
    }

    protected abstract IotProtocolFactory createProtocolFactory();

    @Override
    public ProtocolTimeoutStorage protocolTimeoutStorage() {
        if(this.timeoutStorage != null)
            return this.timeoutStorage;

        return this.timeoutStorage = createProtocolTimeoutStorage();
    }

    protected ProtocolTimeoutStorage createProtocolTimeoutStorage() {
        return new ProtocolTimeoutStorage(name());
    }

    @Override
    public abstract Class<? extends ClientMessage> messageClass();

    /**
     * 短线重连时间间隔(秒)
     * @return
     */
    public long getReconnectTime() {
        return reconnectTime;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        nettyClient();
        protocolFactory();
        protocolTimeoutStorage();
    }
}
