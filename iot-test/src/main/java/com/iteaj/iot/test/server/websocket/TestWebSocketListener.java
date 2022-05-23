package com.iteaj.iot.test.server.websocket;

import com.iteaj.iot.server.websocket.DefaultWebSocketAcceptProtocol;
import com.iteaj.iot.server.websocket.WebSocketServerListener;
import com.iteaj.iot.utils.ByteUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class TestWebSocketListener implements WebSocketServerListener {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public String uri() {
        return "/test";
    }

    @Override
    public void onText(DefaultWebSocketAcceptProtocol protocol) {
        protocol.response(protocol.readText());
        logger.info("读到文本：" + protocol.readText());
    }

    @Override
    public void onClose(DefaultWebSocketAcceptProtocol protocol) {
        logger.info("客户端关闭：" + protocol.getEquipCode());
    }

    @Override
    public void onBinary(DefaultWebSocketAcceptProtocol protocol) {
        protocol.response(protocol.readBinary());
        logger.info("读到二进制：" + ByteUtil.bytesToHex(protocol.readBinary()));
    }
}
