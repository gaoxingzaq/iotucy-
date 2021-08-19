package com.iteaj.iot.client;

import com.iteaj.network.client.IotClient;
import com.iteaj.network.config.ConnectProperties;

/**
 * 创建客户端
 */
public interface ClientFactory {

    IotClient createNewClient(ConnectProperties config);
}
