package com.iteaj.iot.test.server.websocket;

import com.iteaj.iot.AbstractProtocol;
import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.server.protocol.ClientInitiativeProtocol;
import com.iteaj.iot.server.websocket.WebSocketServerComponentAbstract;
import com.iteaj.iot.test.IotTestProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "iot.test", name = "websocket.start", havingValue = "true")
public class TestWebSocketServerComponent extends WebSocketServerComponentAbstract<TestWebSocketMessage> {

    public TestWebSocketServerComponent(IotTestProperties properties) {
        super(properties.getWebsocket());
    }

    @Override
    public String getDesc() {
        return "Websocket服务端测试";
    }

    @Override
    public String getName() {
        return "websocket";
    }

    @Override
    public AbstractProtocol getProtocol(TestWebSocketMessage message) {
        return null;
    }

    @Override
    protected ClientInitiativeProtocol<TestWebSocketMessage> instanceProtocol(TestWebSocketMessage message, ProtocolType type) {
        return null;
    }
}
