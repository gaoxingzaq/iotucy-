package com.iteaj.iot.gateway.tcp.client;

import com.iteaj.iot.client.ClientMessage;
import com.iteaj.iot.gateway.message.GatewayMessageBody;
import com.iteaj.iot.gateway.message.GatewayMessageHead;

/**
 * create time: 2021/9/12
 *
 * @author iteaj
 * @since 1.0
 */
public class GatewayTcpClientMessage extends ClientMessage {

    public GatewayTcpClientMessage(byte[] message) {
        super(message);
    }

    public GatewayTcpClientMessage(GatewayMessageHead head) {
        super(head);
    }

    public GatewayTcpClientMessage(GatewayMessageHead head, GatewayMessageBody body) {
        super(head, body);
    }

    @Override
    protected MessageHead doBuild(byte[] message) {
        return null;
    }
}
