package com.iteaj.iot.test.server.websocket;

import com.iteaj.iot.server.websocket.impl.DefaultWebSocketServerProtocol;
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
        Optional<String> id = protocol.requestMessage().getQueryParam("random");
        DefaultWebSocketServerProtocol.writeGroup(uri(), "random="+id.orElse(""));
    }

    @Override
    public void onClose(DefaultWebSocketServerProtocol protocol) {
        // 关闭相同uri的一组客户端
        Optional<String> id = protocol.requestMessage().getQueryParam("random");
        DefaultWebSocketServerProtocol.closeGroup(uri(), WebSocketCloseStatus.NORMAL_CLOSURE, "random="+id.orElse(""));
    }

    @Override
    public void onBinary(DefaultWebSocketServerProtocol protocol) {
        Optional<String> id = protocol.requestMessage().getQueryParam("random");
        DefaultWebSocketServerProtocol.writeGroup(uri(), ("random="+id.orElse("")).getBytes(StandardCharsets.UTF_8)
                , new WebSocketChannelMatcher(((channel, request) -> request.getQueryParam("random").isPresent()))); // 过滤掉没有random参数的客户端
    }
}
