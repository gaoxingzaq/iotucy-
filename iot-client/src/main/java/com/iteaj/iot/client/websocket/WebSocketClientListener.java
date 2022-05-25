package com.iteaj.iot.client.websocket;

import com.iteaj.iot.client.websocket.impl.DefaultWebSocketClientProtocol;

public interface WebSocketClientListener {

    /**
     * 要监听的uri 需要和请求uri做严格的匹配
     * @return
     */
    String uri();

    /**
     * 连接配置
     * @return
     */
    default WebSocketClientConnectProperties properties() {
        return new WebSocketClientConnectProperties(uri());
    }

    /**
     * 连接完成事件
     * @param protocol
     */
    void onConnect(DefaultWebSocketClientProtocol protocol);

    /**
     * 发送文本帧事件处理
     * @param protocol
     */
    void onText(DefaultWebSocketClientProtocol protocol);

    /**
     * 发送关闭帧事件处理
     * @param protocol
     */
    void onClose(DefaultWebSocketClientProtocol protocol);

    /**
     * 发送二进制事件处理
     * @param protocol
     */
    void onBinary(DefaultWebSocketClientProtocol protocol);
}
