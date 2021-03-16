package com.iteaj.iot.client.udp;

import com.iteaj.iot.client.ClientRequestProtocol;
import com.iteaj.network.client.ClientMessage;
import io.netty.channel.socket.DatagramPacket;

public abstract class UdpRequestProtocol<M extends ClientMessage> extends ClientRequestProtocol<M> {

    private DatagramPacket packet;

    @Override
    protected abstract UdpNettyClient getIotNettyClient();

    @Override
    public Object protocolType() {
        return null;
    }

    public DatagramPacket getPacket() {
        return packet;
    }

    public void setPacket(DatagramPacket packet) {
        this.packet = packet;
    }
}
