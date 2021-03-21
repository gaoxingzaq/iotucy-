package com.iteaj.network.test.server.line;

import com.iteaj.network.message.DeviceMessageHead;
import com.iteaj.network.message.UnParseBodyMessage;
import com.iteaj.network.message.VoidMessageBody;
import io.netty.buffer.ByteBuf;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.UnsupportedEncodingException;

public class LineMessage extends UnParseBodyMessage {

    private String[] content;
    private Logger logger = LoggerFactory.getLogger(LineMessage.class);
    public LineMessage(byte[] message) {
        super(message);
    }

    public LineMessage(PduMessageHead head, byte[] message) {
        super(message);
        this.messageHead = head;
    }

    @Override
    public LineMessage build() throws IOException {
        String message = new String(this.message, "GBK");
        if(message.equals("S")) {
            this.messageHead = new PduMessageHead(null, LineProtocolType.S);
        } else {
            this.content = message.split("\\s");
            String type = LineMessageUtil.getId(this.content, 1);
            if(logger.isDebugEnabled()) {
                logger.debug("设备协议： {} - 设备报文: {}", type, message);
            }
            LineProtocolType pduTradeType = LineProtocolType.valueOf(type);

            String equipCode = null;
            if(pduTradeType == LineProtocolType.login) {
                equipCode = LineMessageUtil.getString(this.content, 3);
            }

            String messageId = null;
            if(LineMessageUtil.startWith(this.content, 2, "tag")) {
                messageId = LineMessageUtil.getString(this.content, 2);
            }

            // 开关类型的报文将转换成 {@link PduTradeType#status}
            if(pduTradeType == LineProtocolType.open || pduTradeType == LineProtocolType.close)
                pduTradeType = LineProtocolType.status;

            PduMessageHead pduMessageHead = new PduMessageHead(messageId, equipCode, pduTradeType);
            pduMessageHead.setCheckSum(LineMessageUtil.endString(this.content, 2));
            this.messageHead = pduMessageHead;
        }

        this.messageBody = new VoidMessageBody(this.message);

        return this;
    }

    public static class PduMessageHead extends DeviceMessageHead {

        private String checkSum;

        public PduMessageHead(String messageId, String equipCode, LineProtocolType tradeType) {
            super(new byte[0], messageId, equipCode, tradeType);
        }

        public PduMessageHead(String equipCode, LineProtocolType tradeType) {
            super(new byte[0], null, equipCode, tradeType);
        }

        public String getCheckSum() {
            return checkSum;
        }

        public void setCheckSum(String checkSum) {
            this.checkSum = checkSum;
        }
    }

    public String[] getContent() {
        return content;
    }

    @Override
    public String toString() {
        try {
            String equipCode = this.getHead() != null ? this.getHead().getEquipCode() : "";
            return "PduMessage{deviceSn=" + equipCode + ", message=" + new String(message, "GBK") + '}';
        } catch (UnsupportedEncodingException e) {
            return e.getMessage();
        }
    }
}
