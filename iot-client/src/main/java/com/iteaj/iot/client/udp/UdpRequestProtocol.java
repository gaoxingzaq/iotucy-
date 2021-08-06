package com.iteaj.iot.client.udp;

import com.iteaj.iot.client.TcpRequestProtocol;
import com.iteaj.network.ProtocolType;
import com.iteaj.network.client.ClientMessage;
import io.netty.channel.socket.DatagramPacket;

public abstract class UdpRequestProtocol<M extends ClientMessage> extends TcpRequestProtocol<M> {

    private DatagramPacket packet;

    @Override
    protected UdpSocketClient getIotNettyClient() {
        return (UdpSocketClient) super.getIotNettyClient();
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
