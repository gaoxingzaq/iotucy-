package com.iteaj.iot.websocket;

import com.iteaj.iot.message.DefaultMessageBody;

public class WebSocketCloseBody extends DefaultMessageBody {

    private String reasonText;

    public WebSocketCloseBody() {}

    public WebSocketCloseBody(String reasonText) {
        this.reasonText = reasonText;
    }

    public WebSocketCloseBody(byte[] binaryData) {
        super(binaryData);
    }

    /**
     * the content of the frame. Must be 2 byte integer followed by optional UTF-8 encoded string.
     */
    @Override
    public byte[] getMessage() {
        return super.getMessage();
    }

    public String getReasonText() {
        return reasonText;
    }

    public void setReasonText(String reasonText) {
        this.reasonText = reasonText;
    }
}
