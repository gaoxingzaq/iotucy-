package com.iteaj.iot.test.client.websocket;

import com.iteaj.iot.client.websocket.DefaultWebSocketClientProtocol;
import com.iteaj.iot.client.websocket.WebSocketClientListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "iot.server", name = "websocket.start", havingValue = "true")
public class TestWebsocketClientListener implements WebSocketClientListener {

    @Override
    public String uri() {
        return "ws://127.0.0.1:8088/test?id=1&test=2";
    }

    @Override
    public void onConnect(DefaultWebSocketClientProtocol protocol) {
        String id = protocol.requestMessage().getQueryParam("id").get();
//        protocol.response("测试发送文本...");
    }

    @Override
    public void onText(DefaultWebSocketClientProtocol protocol) {

    }

    @Override
    public void onClose(DefaultWebSocketClientProtocol protocol) {

    }

    @Override
    public void onBinary(DefaultWebSocketClientProtocol protocol) {

    }
}
