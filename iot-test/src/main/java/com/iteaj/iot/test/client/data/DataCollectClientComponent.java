package com.iteaj.iot.test.client.data;

import com.iteaj.iot.AbstractProtocol;
import com.iteaj.iot.client.ClientConnectProperties;
import com.iteaj.iot.client.TcpSocketClient;
import com.iteaj.iot.client.component.TcpClientComponent;

public class DataCollectClientComponent extends TcpClientComponent<DataCollectClientMessage> {

    public DataCollectClientComponent(ClientConnectProperties config) {
        super(config);
    }

    @Override
    public TcpSocketClient createNewClient(ClientConnectProperties config) {
        return null;
    }

    @Override
    public String getName() {
        return "数据采集";
    }

    @Override
    public String getDesc() {
        return "用于Redis、Taos等数据存储测试";
    }

    @Override
    public AbstractProtocol getProtocol(DataCollectClientMessage message) {
        return null;
    }
}
