package com.iteaj.iot.client.udp;

import com.iteaj.iot.client.protocol.SocketClientProtocol;
import com.iteaj.network.ProtocolType;
import com.iteaj.network.client.ClientMessage;
import io.netty.channel.socket.DatagramPacket;

public abstract class UdpRequestProtocol<M extends ClientMessage> extends SocketClientProtocol<M> {

    private DatagramPacket packet;

    public UdpSocketClient getIotClient() {
        return (UdpSocketClient) super.getIotClient();
    }

    @Override
    public abstract ProtocolType protocolType();

    public DatagramPacket getPacket() {
        return packet;
    }

    public void setPacket(DatagramPacket packet) {
        this.packet = packet;
    }
}
