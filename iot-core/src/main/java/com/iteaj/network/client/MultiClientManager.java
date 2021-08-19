package com.iteaj.network.client;

/**
 * 多客户端管理, 比如使用在分布式集群
 */
public interface MultiClientManager {

    /**
     * 新增客户端
     * @param clientKey
     */
    void addClient(Object clientKey, IotClient value);

    /**
     * 获取客户端
     * @param clientKey
     * @return
     */
    IotClient getClient(Object clientKey);

    /**
     * 移除客户端
     * @param clientKey
     * @return
     */
    IotClient removeClient(Object clientKey);

    ClientComponent getClientComponent();
}
