package com.iteaj.iot.client.http;

import com.iteaj.network.client.ClientComponent;
import com.iteaj.network.client.IotClient;

import java.util.function.Consumer;

/**
 * http客户端
 * @see okhttp3.OkHttpClient
 */
public class HttpClient implements IotClient<Object> {

    @Override
    public int getPort() {
        return 0;
    }

    @Override
    public String getHost() {
        return null;
    }

    @Override
    public void init(Object arg) { }

    @Override
    public void connect(Consumer<Boolean> consumer, long timeout) {

    }

    @Override
    public void disconnect() {
        throw new UnsupportedOperationException();
    }

    @Override
    public ClientComponent getClientComponent() {
        return null;
    }
}
