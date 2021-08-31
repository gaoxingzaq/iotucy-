package com.iteaj.network.test;

import com.iteaj.iot.client.IotClientBootstrap;
import com.iteaj.iot.client.SocketClient;
import com.iteaj.iot.client.component.SingleTcpClientComponent;
import com.iteaj.iot.client.protocol.ClientInitiativeProtocol;
import com.iteaj.network.ProtocolException;
import com.iteaj.network.client.ClientComponent;
import com.iteaj.network.client.ClientMessage;
import com.iteaj.network.client.IotClient;
import com.iteaj.network.test.client.ClientTestMessage;

public abstract class MultiClientInitiativeProtocol<C extends ClientMessage> extends ClientInitiativeProtocol<C> {

    @Override
    public SocketClient getIotClient() {
        ClientComponent clientComponent = IotClientBootstrap.getClientComponentFactory().getByClass(requestMessage.getClass());
        if(clientComponent instanceof SingleTcpClientComponent && getClientKey() != null) {
            throw new IllegalStateException("组件["+clientComponent.getName()+"]属于单客户端组件, 不支持使用方法 #request(host, port)");
        }

        String equipCode = requestMessage.getHead().getEquipCode();
        IotClient client = clientComponent.getClient(equipCode);
        if(client != null) {
            return (SocketClient) client;
        } else {
            throw new ProtocolException("不存在对应的客户端["+equipCode+"]");
        }
    }
}
