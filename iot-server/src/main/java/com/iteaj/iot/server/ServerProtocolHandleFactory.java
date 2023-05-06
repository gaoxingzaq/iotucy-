package com.iteaj.iot.server;

import com.iteaj.iot.Protocol;
import com.iteaj.iot.business.ProtocolHandleFactory;

public class ServerProtocolHandleFactory extends ProtocolHandleFactory<ServerProtocolHandle> {

    private static final ServerProtocolHandleFactory instance = new ServerProtocolHandleFactory();

    protected ServerProtocolHandleFactory() { }

    public static ServerProtocolHandleFactory getInstance() {
        return ServerProtocolHandleFactory.instance;
    }

}
