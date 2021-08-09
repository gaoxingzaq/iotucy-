package com.iteaj.network.client;

public interface IotClient<T> {

    int getPort();

    String getHost();

    void init(T arg);

    void connect();

    ClientComponent getClientComponent();
}
