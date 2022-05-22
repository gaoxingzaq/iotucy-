package com.iteaj.iot.server.websocket;

import com.iteaj.iot.websocket.WebSocketMessage;
import io.netty.handler.codec.http.HttpRequest;

public interface WebSocketServerMessage extends WebSocketMessage {

    HttpRequest request();

    WebSocketMessage setRequest(HttpRequest request);
}
