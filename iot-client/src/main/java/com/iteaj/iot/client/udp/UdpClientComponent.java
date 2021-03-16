package com.iteaj.iot.client.udp;

import com.iteaj.iot.client.ClientComponent;

public abstract class UdpClientComponent extends ClientComponent {

    @Override
    protected abstract UdpNettyClient createNettyClient();

}
