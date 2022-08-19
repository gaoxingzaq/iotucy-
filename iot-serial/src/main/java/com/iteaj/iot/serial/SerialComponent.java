package com.iteaj.iot.serial;

import com.fazecast.jSerialComm.SerialPort;
import com.iteaj.iot.ConcurrentStorageManager;
import com.iteaj.iot.IotProtocolFactory;
import com.iteaj.iot.client.ClientComponent;
import com.iteaj.iot.client.ClientConnectProperties;
import com.iteaj.iot.client.IotClient;
import com.iteaj.iot.codec.filter.CombinedFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class SerialComponent extends ConcurrentStorageManager<String, IotClient> implements ClientComponent<SerialMessage> {

    private static final String NAME = "串口组件";
    private static final String DESC = "支持windows、mac、linux等串口通讯";

    private SerialConnectProperties connectProperties;
    private Logger logger = LoggerFactory.getLogger(getClass());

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
        if(this.getConfig() != null) {
            this.createNewClient(this.getConfig()).init(args);
        }
    }

    @Override
    public IotProtocolFactory protocolFactory() {
        return null;
    }

    @Override
    public SerialConnectProperties getConfig() {
        return this.connectProperties;
    }

    @Override
    public SerialClient getClient() {
        if(this.getConfig() != null) {
            return (SerialClient) this.getClient(getConfig());
        } else {
            return null;
        }
    }

    @Override
    public void connect() {
        SerialClient client = this.getClient();
        if(client != null) {
            client.connect(null, 0);
        }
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
        IotClient client = this.getClient(config);
        if(client == null) {
            this.addClient(config, client = new SerialClient(this, (SerialConnectProperties) config));
        }

        return client;
    }

    @Override
    public Optional<CombinedFilter> getFilter() {
        return Optional.empty();
    }

    @Override
    public void finished() {
        ClientComponent.super.finished();
        if(logger.isInfoEnabled()) {
            if(this.getConfig()== null) {
                logger.info("启用串口组件成功 - 简介: {}", getDesc());
            } else {
                logger.info("启用串口组件成功 - 默认串口: {} - 简介: {}", this.getConfig(), getDesc());
            }
        }
    }
}
