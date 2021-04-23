package com.iteaj.network.server;

import com.iteaj.network.AbstractMessage;
import com.iteaj.network.AbstractProtocol;

/**
 * 用来声明此协议是一个服务端协议
 * @param <M>
 */
public abstract class AbstractServerProtocol<M extends AbstractMessage> extends AbstractProtocol<M> {

    public AbstractServerProtocol(String equipCode) {
        super(equipCode);
    }

    public AbstractServerProtocol(M requestMessage, M responseMessage) {
        super(requestMessage, responseMessage);
    }
}
