package com.iteaj.network.client;

import com.iteaj.network.AbstractProtocol;
import com.iteaj.network.ProtocolPreservable;

/**
 * 用来声明此协议是客户端协议
 * @param <M>
 */
public abstract class AbstractClientProtocol<M extends ClientMessage> extends AbstractProtocol<M> implements ProtocolPreservable, ClientProtocol<M> {

    @Override
    public M requestMessage() {
        return super.requestMessage();
    }

    @Override
    public M responseMessage() {
        return super.responseMessage();
    }

    @Override
    public abstract AbstractClientProtocol buildRequestMessage();

    @Override
    public abstract AbstractClientProtocol buildResponseMessage();
}
