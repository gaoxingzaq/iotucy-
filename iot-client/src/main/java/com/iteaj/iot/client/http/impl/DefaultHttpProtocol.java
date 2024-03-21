package com.iteaj.iot.client.http.impl;

import com.iteaj.iot.client.http.ClientHttpProtocol;
import okhttp3.RequestBody;

import java.util.Map;

public class DefaultHttpProtocol extends ClientHttpProtocol<DefaultHttpClientMessage> {

    protected DefaultHttpProtocol(DefaultHttpClientMessage requestMessage) {
        super(requestMessage);
    }

    public static DefaultHttpProtocol get(String url) {
        return new DefaultHttpProtocol(DefaultHttpClientMessage.get(url));
    }

    public static DefaultHttpProtocol get(String url, Map<String, Object> query) {
        return new DefaultHttpProtocol(DefaultHttpClientMessage.get(url, query));
    }

    public static DefaultHttpProtocol post(String url) {
        return new DefaultHttpProtocol(DefaultHttpClientMessage.post(url));
    }

    public static DefaultHttpProtocol post(String url, Map<String, Object> query) {
        return new DefaultHttpProtocol(DefaultHttpClientMessage.post(url, query));
    }

    public static DefaultHttpProtocol post(String url, Map<String, Object> query, Map<String, String> body) {
        return new DefaultHttpProtocol(DefaultHttpClientMessage.post(url, query, body));
    }

    public static DefaultHttpProtocol post(String url, Map<String, Object> query, RequestBody body) {
        return new DefaultHttpProtocol(DefaultHttpClientMessage.post(url, query, body));
    }

    @Override
    protected DefaultHttpClientMessage doBuildRequestMessage() {
        return this.requestMessage();
    }

    @Override
    protected void doBuildResponseMessage(DefaultHttpClientMessage message) { }

    @Override
    public <T> T protocolType() {
        return null;
    }
}
