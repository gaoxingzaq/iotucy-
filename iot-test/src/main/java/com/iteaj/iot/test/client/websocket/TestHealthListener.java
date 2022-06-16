package com.iteaj.iot.test.client.websocket;

import com.iteaj.iot.client.websocket.WebSocketClientConnectProperties;
import com.iteaj.iot.client.websocket.WebSocketClientListener;
import com.iteaj.iot.client.websocket.impl.DefaultWebSocketClientProtocol;
import com.iteaj.iot.server.IotServerProperties;
import com.iteaj.iot.test.IotTestHandle;
import io.netty.handler.codec.http.websocketx.WebSocketScheme;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

/**
 * health endpoint 测试
 */
@Component
@ConditionalOnProperty(prefix = "iot.server", name = "websocket.start", havingValue = "true")
public class TestHealthListener implements WebSocketClientListener, IotTestHandle {

    @Autowired
    private IotServerProperties serverProperties;
    @Autowired
    private ThreadPoolTaskScheduler taskScheduler;
    private WebSocketClientConnectProperties healthEndpointProperties;

    @Override
    public String uri() {
        IotServerProperties.WebSocketConnectProperties websocket = serverProperties.getWebsocket();
        healthEndpointProperties = new WebSocketClientConnectProperties(WebSocketScheme.WS, websocket.getHost(), websocket.getPort(), "/iot/endpoint/health");
        return healthEndpointProperties.getUri().toString();
    }

    @Override
    public void onConnect(DefaultWebSocketClientProtocol protocol) {

    }

    @Override
    public void onText(DefaultWebSocketClientProtocol protocol) {
        String text = protocol.getText();
        System.out.println(text);
    }

    @Override
    public void onClose(DefaultWebSocketClientProtocol protocol) {

    }

    @Override
    public void onBinary(DefaultWebSocketClientProtocol protocol) {
        byte[] binaryData = protocol.getBinaryData();
    }

    @Override
    public void start() throws Exception {
        taskScheduler.scheduleWithFixedDelay(() -> {
            DefaultWebSocketClientProtocol.writer(this.healthEndpointProperties, "health endpoint测试");
        }, Instant.now().plusSeconds(5), Duration.ofSeconds(30));
        DefaultWebSocketClientProtocol.writer(this.healthEndpointProperties, "health endpoint测试".getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public int getOrder() {
        return 1508;
    }
}
