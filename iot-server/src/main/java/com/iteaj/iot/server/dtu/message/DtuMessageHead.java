package com.iteaj.iot.server.dtu.message;

import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.message.DefaultMessageHead;

/**
 * DTU报文头
 */
public class DtuMessageHead extends DefaultMessageHead {

    public DtuMessageHead(byte[] message) {
        super(message);
    }

    public DtuMessageHead(String equipCode, String messageId, ProtocolType type) {
        super(equipCode, messageId, type);
    }
}
