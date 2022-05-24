package com.iteaj.iot.test.client.websocket;

import com.iteaj.iot.client.websocket.DefaultWebSocketClientComponent;
import com.iteaj.iot.client.websocket.DefaultWebSocketClientProtocol;
import com.iteaj.iot.client.websocket.WebSocketClientConnectProperties;
import com.iteaj.iot.client.websocket.WebSocketClientListener;
import com.iteaj.iot.server.IotServerProperties;
import com.iteaj.iot.test.IotTestProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

/**
 * Websocket group测试
 */
@Component
@ConditionalOnProperty(prefix = "iot.server", name = "websocket.start", havingValue = "true")
public class TestGroupClientListener implements WebSocketClientListener, InitializingBean {

    @Autowired
    private IotTestProperties properties;
    @Autowired
    private IotServerProperties serverProperties;
    @Autowired
    private ThreadPoolTaskScheduler scheduler;
    private Logger logger = LoggerFactory.getLogger(getClass());
    private WebSocketClientConnectProperties clientConnectProperties;
    @Autowired
    private DefaultWebSocketClientComponent defaultWebSocketClientComponent;

    @Override
    public String uri() {
        String host = properties.getHost();
        IotServerProperties.WebSocketConnectProperties websocket = serverProperties.getWebsocket();
        clientConnectProperties = new WebSocketClientConnectProperties(String.format("ws://%s:%d/group", host, websocket.getPort()));
        return clientConnectProperties.getUri().toString();
    }

    @Override
    public void onConnect(DefaultWebSocketClientProtocol protocol) {

    }

    @Override
    public void onText(DefaultWebSocketClientProtocol protocol) {
        URI uri = protocol.requestMessage().getProperties().getUri();
        logger.info("组测试(websocket) 文本测试 - uri：{} - 参数：{} - 状态：通过", uri, protocol.getText());
    }

    @Override
    public void onClose(DefaultWebSocketClientProtocol protocol) {

    }

    @Override
    public void onBinary(DefaultWebSocketClientProtocol protocol) {
        URI uri = protocol.requestMessage().getProperties().getUri();
        logger.info("组测试(websocket) 二进制测试 - uri：{} - 参数：{} - 状态：通过", uri, new String(protocol.getBinaryData(), StandardCharsets.UTF_8));
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        scheduler.schedule(() -> {
            // 创建8个客户端
            for (int i = 0; i < 8; i++) {
                String host = properties.getHost();
                IotServerProperties.WebSocketConnectProperties websocket = serverProperties.getWebsocket();
                String format = String.format("ws://%s:%d/group?id=%d", host, websocket.getPort(), i);
                defaultWebSocketClientComponent.createNewClientAndConnect(new WebSocketClientConnectProperties(format));
            }
        }, Instant.now().plusSeconds(8));

        scheduler.schedule(() -> {
            DefaultWebSocketClientProtocol.writer(clientConnectProperties, "触发写文本组测试");
            DefaultWebSocketClientProtocol.writer(clientConnectProperties, "触发写二进制组测试".getBytes(StandardCharsets.UTF_8));
        }, Instant.now().plusSeconds(16));
    }
}
