package com.iteaj.iot.serial;

import com.fazecast.jSerialComm.SerialPort;
import com.iteaj.iot.ConcurrentStorageManager;
import com.iteaj.iot.IotProtocolFactory;
import com.iteaj.iot.client.ClientComponent;
import com.iteaj.iot.client.ClientConnectProperties;
import com.iteaj.iot.client.IotClient;
import com.iteaj.iot.codec.filter.CombinedFilter;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class SerialComponent extends ConcurrentStorageManager<String, IotClient> implements ClientComponent<SerialMessage> {

    private static final String NAME = "串口组件";
    private static final String DESC = "支持windows、mac、linux等串口通讯";

    private SerialConnectProperties connectProperties;

    public SerialComponent() { }

    public SerialComponent(SerialConnectProperties connectProperties) {
        this.connectProperties = connectProperties;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getDesc() {
        return DESC;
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
    public SerialClient getClient() {
        return (SerialClient) this.getClient(getConfig());
    }

    @Override
    public void connect() {

    }

    /**
     * 返回所有可用的端口
     * @return
     */
    public SerialPort[] available() {
        return SerialPort.getCommPorts();
    }

    @Override
    public synchronized void addClient(Object clientKey, IotClient value) {
        if(!this.isExists(clientKey.toString())) {
            this.add(clientKey.toString(), value);
        }
    }

    @Override
    public IotClient getClient(Object clientKey) {
        return this.get(clientKey.toString());
    }

    @Override
    public IotClient removeClient(Object clientKey) {
        return this.remove(clientKey.toString());
    }

    @Override
    public List<IotClient> clients() {
        return this.getMapper().values().stream().collect(Collectors.toList());
    }

    @Override
    public void setClientComponent(ClientComponent component) {

    }

    @Override
    public IotClient createNewClient(ClientConnectProperties config) {
        return new SerialClient(this, (SerialConnectProperties) config);
    }

    @Override
    public Optional<CombinedFilter> getFilter() {
        return Optional.empty();
    }
}
