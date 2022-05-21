package com.iteaj.iot.websocket;

import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.message.DefaultMessageHead;
import io.netty.handler.codec.http.websocketx.WebSocketCloseStatus;

public class WebSocketCloseHead extends DefaultMessageHead {

    private int rsv;
    private WebSocketCloseStatus status;

    public WebSocketCloseHead(String equipCode, ProtocolType type) {
        this(equipCode, type, WebSocketCloseStatus.NORMAL_CLOSURE);
    }

    public WebSocketCloseHead(String equipCode, ProtocolType type, WebSocketCloseStatus status) {
        super(equipCode, null, type);
        this.status = status;
    }

    public WebSocketCloseHead(String equipCode, ProtocolType type, int rsv) {
        super(equipCode, null, type);
        this.rsv = rsv;
    }

    public int getRsv() {
        return rsv;
    }

    public void setRsv(int rsv) {
        this.rsv = rsv;
    }

    public WebSocketCloseStatus getStatus() {
        return status;
    }

    public void setStatus(WebSocketCloseStatus status) {
        this.status = status;
    }
}
