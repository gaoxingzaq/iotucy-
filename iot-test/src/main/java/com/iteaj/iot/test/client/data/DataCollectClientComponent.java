package com.iteaj.iot.test.client.data;

import com.iteaj.iot.AbstractProtocol;
import com.iteaj.iot.client.ClientConnectProperties;
import com.iteaj.iot.client.TcpSocketClient;
import com.iteaj.iot.client.component.LengthFieldBasedFrameClientComponent;
import com.iteaj.iot.client.component.TcpClientComponent;

/**
 * 数据采集客户端测试组件
 * 使用长度字段解码器解码
 */
public class DataCollectClientComponent extends LengthFieldBasedFrameClientComponent<DataCollectClientMessage> {

    public DataCollectClientComponent(ClientConnectProperties config) {
        super(config, 512, 0, 4);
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
