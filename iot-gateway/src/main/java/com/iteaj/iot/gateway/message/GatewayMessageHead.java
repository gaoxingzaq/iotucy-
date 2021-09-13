package com.iteaj.iot.gateway.message;

import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.message.DefaultMessageHead;

/**
 * 网关报文头
 * --------------------------------------
 * |                                    |
 * --------------------------------------
 */
public class GatewayMessageHead extends DefaultMessageHead {

    public GatewayMessageHead(byte[] message) {
        super(message);
    }

    public GatewayMessageHead(String equipCode, String messageId, ProtocolType type) {
        super(equipCode, messageId, type);
    }
}
