package com.iteaj.iot.websocket;

import io.netty.handler.codec.http.HttpRequest;

public interface WebSocketServerMessage extends WebSocketMessage {

    HttpRequest request();

    WebSocketMessage setRequest(HttpRequest request);
}
