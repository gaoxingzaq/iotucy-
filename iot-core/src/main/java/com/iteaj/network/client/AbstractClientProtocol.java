package com.iteaj.network.client;

import com.iteaj.network.AbstractMessage;
import com.iteaj.network.AbstractProtocol;

/**
 * 用来声明此协议是客户端协议
 * @param <M>
 */
public abstract class AbstractClientProtocol<M extends AbstractMessage> extends AbstractProtocol<M> {

    public AbstractClientProtocol(String equipCode) {
        super(equipCode);
    }

    public AbstractClientProtocol(M requestMessage, M responseMessage) {
        super(requestMessage, responseMessage);
    }
}
