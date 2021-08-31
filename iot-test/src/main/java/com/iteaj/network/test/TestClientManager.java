package com.iteaj.network.test;

import com.iteaj.network.ConcurrentStorageManager;
import com.iteaj.network.client.ClientComponent;
import com.iteaj.network.client.IotClient;
import com.iteaj.network.client.MultiClientManager;
import com.iteaj.network.config.ConnectProperties;

import java.util.Collection;

public class TestClientManager extends ConcurrentStorageManager<String, IotClient> implements MultiClientManager {

    private ClientComponent clientComponent;

    @Override
    public void addClient(Object clientKey, IotClient value) {
        this.add(getClientKey(clientKey), value);
    }

    @Override
    public IotClient getClient(Object clientKey) {
        return get(this.getClientKey(clientKey));
    }

    @Override
    public IotClient removeClient(Object clientKey) {
        return remove(this.getClientKey(clientKey));
    }

    @Override
    public Collection<IotClient> clients() {
        return this.getMapper().values();
    }

    @Override
    public ClientComponent getClientComponent() {
        return this.clientComponent;
    }

    @Override
    public void setClientComponent(ClientComponent component) {
        this.clientComponent = component;
    }

    protected String getClientKey(Object clientKey) {
        if(clientKey instanceof ConnectProperties) {
            return ((ConnectProperties) clientKey).getHost() + ":" + ((ConnectProperties) clientKey).getPort();
        } else if(clientKey instanceof String){
            return (String) clientKey;
        } else {
            throw new IllegalArgumentException("不支持的[clientKey] 必须是[ConnectProperties or String]类型");
        }
    }
}
