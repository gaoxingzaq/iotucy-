package com.iteaj.iot.client.udp;

import com.iteaj.network.client.ClientComponent;
import com.iteaj.network.client.IotClient;
import com.iteaj.network.IotProtocolFactory;
import com.iteaj.network.ProtocolFactory;
import com.iteaj.network.ProtocolTimeoutStorage;
import com.iteaj.network.client.ClientMessage;
import org.springframework.beans.factory.InitializingBean;

public abstract class UdpClientComponent implements ClientComponent, InitializingBean {

    private UdpSocketClient iotClient;
    private IotProtocolFactory protocolFactory;

    @Override
    public void init(Object ...args) {
        this.getClient().init(args[0]);
    }

    protected abstract UdpSocketClient createClient();

    @Override
    public IotClient getClient() {
        if(this.iotClient != null) {
            return this.iotClient;
        } else {
            return this.iotClient = createClient();
        }
    }

    @Override
    public IotProtocolFactory protocolFactory() {
        if(null != protocolFactory)
            return protocolFactory;

        this.protocolFactory = createProtocolFactory();
        if(this.protocolFactory instanceof ProtocolFactory) {
            ((ProtocolFactory<?>) this.protocolFactory).setDelegation(createProtocolTimeoutStorage());
        }

        return this.protocolFactory;
    }

    protected abstract IotProtocolFactory createProtocolFactory();

    protected ProtocolTimeoutStorage createProtocolTimeoutStorage() {
        return new ProtocolTimeoutStorage(getName());
    }

    @Override
    public abstract Class<? extends ClientMessage> messageClass();

    /**
     * 短线重连时间间隔(秒)
     * @return 0 udp不需要重连功能
     */
    public long getReconnectTime() {
        return 0;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        getClient();
        protocolFactory();
    }
}
