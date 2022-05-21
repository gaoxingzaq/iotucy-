package com.iteaj.iot.server.websocket;

/**
 * 监听websocket帧事件处理器
 */
public interface WebSocketFrameListener {

    /**
     * 要监听的uri 需要和请求uri做严格的匹配
     * @return
     */
    String uri();

    /**
     * 发送文本帧事件处理
     * @param protocol
     */
    void onText(DefaultWebSocketAcceptProtocol protocol);

    /**
     * 发送关闭帧事件处理
     * @param protocol
     */
    void onClose(DefaultWebSocketAcceptProtocol protocol);

    /**
     * 发送二进制事件处理
     * @param protocol
     */
    void onBinary(DefaultWebSocketAcceptProtocol protocol);
}
