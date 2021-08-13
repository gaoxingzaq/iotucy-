package com.iteaj.iot.client.protocol;

import com.iteaj.network.AbstractProtocol;
import com.iteaj.network.business.BusinessFactory;
import com.iteaj.network.client.ClientMessage;

/**
 * 首先它是一个客户端协议
 * 其次它属于服务端主动请求客户端的协议
 * @param <C>
 */
public abstract class ServerInitiativeProtocol<C extends ClientMessage> extends ClientSocketProtocol<C>{

    public ServerInitiativeProtocol(C requestMessage) {
        this.requestMessage = requestMessage;
    }

    @Override
    public AbstractProtocol buildRequestMessage() {
        return null;
    }

    @Override
    public AbstractProtocol buildResponseMessage() {
        return null;
    }

    @Override
    public AbstractProtocol exec(BusinessFactory factory) {
        return null;
    }

    @Override
    public <T> T protocolType() {
        return null;
    }
}
