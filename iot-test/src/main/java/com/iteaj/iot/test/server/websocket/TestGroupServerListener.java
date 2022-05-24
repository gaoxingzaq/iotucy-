package com.iteaj.iot.test.server.websocket;

import com.iteaj.iot.server.websocket.DefaultWebSocketServerProtocol;
import com.iteaj.iot.server.websocket.WebSocketChannelMatcher;
import com.iteaj.iot.server.websocket.WebSocketServerListener;
import io.netty.handler.codec.http.websocketx.WebSocketCloseStatus;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Component
@ConditionalOnProperty(prefix = "iot.server", name = "websocket.start", havingValue = "true")
public class TestGroupServerListener implements WebSocketServerListener {

    @Override
    public String uri() {
        return "/group";
    }

    @Override
    public void onText(DefaultWebSocketServerProtocol protocol) {
        Optional<String> id = protocol.requestMessage().getQueryParam("id");
        DefaultWebSocketServerProtocol.writeGroup(uri(), "id="+id.orElse(""));
    }

    @Override
    public void onClose(DefaultWebSocketServerProtocol protocol) {
        DefaultWebSocketServerProtocol.closeGroup(uri(), WebSocketCloseStatus.NORMAL_CLOSURE, "组关闭测试");
    }

    @Override
    public void onBinary(DefaultWebSocketServerProtocol protocol) {
        Optional<String> id = protocol.requestMessage().getQueryParam("id");
        DefaultWebSocketServerProtocol.writeGroup(uri(), ("id="+id.orElse(""))
                .getBytes(StandardCharsets.UTF_8), new WebSocketChannelMatcher(((channel, request) -> request.getQueryParam("id").isPresent())));
    }
}
