package com.iteaj.network.server.service;

import com.iteaj.network.server.ServerProtocolHandle;
import com.iteaj.network.server.protocol.ClientInitiativeProtocol;

public interface ClientRequestHandle<T extends ClientInitiativeProtocol>  extends ServerProtocolHandle<T> {


}
