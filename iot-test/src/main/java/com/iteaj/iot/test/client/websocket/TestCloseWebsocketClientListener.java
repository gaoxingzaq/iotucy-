package com.iteaj.iot.test.client.websocket;

import com.iteaj.iot.client.websocket.DefaultWebSocketClientProtocol;
import com.iteaj.iot.client.websocket.WebSocketClientListener;
import com.iteaj.iot.test.IotTestProperties;
import io.netty.handler.codec.http.websocketx.WebSocketCloseStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "iot.server", name = "websocket.start", havingValue = "true")
public class TestCloseWebsocketClientListener implements WebSocketClientListener {

    @Autowired
    private IotTestProperties properties;

    @Override
    public String uri() {
        String host = properties.getHost();
        return "ws://"+host+":8088/close";
    }

    @Override
    public void onConnect(DefaultWebSocketClientProtocol protocol) {
        // 链接上之后直接关闭
        protocol.response(WebSocketCloseStatus.NORMAL_CLOSURE, "测试关闭");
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
