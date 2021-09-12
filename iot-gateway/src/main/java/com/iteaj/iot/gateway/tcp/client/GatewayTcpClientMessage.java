package com.iteaj.iot.gateway.tcp.client;

import com.iteaj.iot.client.ClientMessage;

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

    public GatewayTcpClientMessage(MessageHead head) {
        super(head);
    }

    public GatewayTcpClientMessage(MessageHead head, MessageBody body) {
        super(head, body);
    }

    @Override
    protected MessageHead doBuild(byte[] message) {
        return null;
    }
}
