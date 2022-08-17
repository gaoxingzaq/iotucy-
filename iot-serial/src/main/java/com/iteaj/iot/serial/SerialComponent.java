package com.iteaj.iot.serial;

import com.iteaj.iot.IotProtocolFactory;
import com.iteaj.iot.client.ClientComponent;
import com.iteaj.iot.client.ClientConnectProperties;
import com.iteaj.iot.client.IotClient;
import com.iteaj.iot.codec.filter.CombinedFilter;

import java.util.List;
import java.util.Optional;

public class SerialComponent implements ClientComponent<SerialMessage> {

    @Override
    public String getName() {
        return null;
    }

    @Override
    public String getDesc() {
        return null;
    }

    @Override
    public long startTime() {
        return 0;
    }

    @Override
    public void init(Object... args) {

    }

    @Override
    public IotProtocolFactory protocolFactory() {
        return null;
    }

    @Override
    public ClientConnectProperties getConfig() {
        return null;
    }

    @Override
    public IotClient getClient() {
        return null;
    }

    @Override
    public void connect() {

    }

    @Override
    public void addClient(Object clientKey, IotClient value) {

    }

    @Override
    public IotClient getClient(Object clientKey) {
        return null;
    }

    @Override
    public IotClient removeClient(Object clientKey) {
        return null;
    }

    @Override
    public List<IotClient> clients() {
        return null;
    }

    @Override
    public void setClientComponent(ClientComponent component) {

    }

    @Override
    public IotClient createNewClient(ClientConnectProperties config) {
        return null;
    }

    @Override
    public Optional<CombinedFilter> getFilter() {
        return Optional.empty();
    }
}
