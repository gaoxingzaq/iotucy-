package com.iteaj.network.client;

import java.util.function.Consumer;

public interface IotClient<T> {

    int getPort();

    String getHost();

    void init(T arg);

    ClientComponent getClientComponent();

    /**
     * 连接远程服务器
     * @param consumer 连接回调
     * @param timeout (毫秒) 连接超时时间 0表示不同步
     */
    void connect(Consumer<Boolean> consumer, long timeout);

    /**
     * 断开连接
     */
    void disconnect();
}
