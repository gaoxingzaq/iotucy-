package com.iteaj.iot.simulator.dtu;

import com.iteaj.iot.client.TcpSocketClient;
import com.iteaj.iot.client.component.TcpClientComponent;
import io.netty.channel.ChannelInboundHandler;

public class SimulatorDtuClient extends TcpSocketClient {

    public SimulatorDtuClient(TcpClientComponent clientComponent, SimulatorDtuConnectProperties config) {
        super(clientComponent, config);
    }

    @Override
    protected ChannelInboundHandler createProtocolDecoder() {
        return null;
    }
}
