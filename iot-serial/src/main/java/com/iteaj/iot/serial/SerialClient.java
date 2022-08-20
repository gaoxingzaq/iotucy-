package com.iteaj.iot.serial;

import com.fazecast.jSerialComm.SerialPort;
import com.fazecast.jSerialComm.SerialPortDataListener;
import com.iteaj.iot.client.ClientComponent;
import com.iteaj.iot.client.IotClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Consumer;

public class SerialClient implements IotClient<Object> {

    private SerialPort serialPort;
    private SerialComponent serialComponent;
    private SerialConnectProperties connectProperties;
    private Logger logger = LoggerFactory.getLogger(getClass());

    public SerialClient(SerialComponent serialComponent, SerialConnectProperties connectProperties) {
        this.serialComponent = serialComponent;
        this.connectProperties = connectProperties;
    }

    public boolean isOpen() {
        return this.serialPort.isOpen();
    }

    @Override
    public int getPort() {
        throw new UnsupportedOperationException("不支持的操作");
    }

    @Override
    public String getHost() {
        return this.connectProperties.getHost();
    }

    @Override
    public void init(Object arg) {
        this.serialPort = SerialPort.getCommPort(this.connectProperties.connectKey());
    }

    /**
     * 打开串口
     * @return
     */
    public boolean open() {
        return this.connect(null, 0);
    }

    @Override
    public Boolean connect(Consumer<?> consumer, long timeout) {
        boolean openPort = this.serialPort.openPort(this.connectProperties.getSafetySleepTime()
                , this.connectProperties.getSendDeviceQueueSize()
                , this.connectProperties.getReceiveDeviceQueueSize());
        if(consumer != null) {
            ((Consumer<Boolean>) consumer).accept(openPort);
        } else {
            if(openPort) {
                if(logger.isInfoEnabled()) {
                    logger.info("串口客户端 打开串口成功 - 串口：{}", this.connectProperties);
                }
            } else {
                logger.error("串口客户端 打开串口失败 - 串口：{}", this.connectProperties);
            }
        }

        return openPort;
    }

    /**
     * 增加数据监听
     * @param dataListener
     * @return
     */
    public boolean addDataListener(SerialPortDataListener dataListener) {
        return this.getSerialPort().addDataListener(dataListener);
    }

    /**
     * 关闭串口
     * @param remove 是否移除 如果{@code true}将直接移除此连接
     * @return
     */
    @Override
    public Boolean disconnect(boolean remove) {
        if(remove) {
            this.getClientComponent().removeClient(this.getConnectProperties());
        }

        return this.serialPort.closePort();
    }

    @Override
    public ClientComponent getClientComponent() {
        return this.serialComponent;
    }

    public SerialPort getSerialPort() {
        return serialPort;
    }

    public SerialConnectProperties getConnectProperties() {
        return connectProperties;
    }
}
