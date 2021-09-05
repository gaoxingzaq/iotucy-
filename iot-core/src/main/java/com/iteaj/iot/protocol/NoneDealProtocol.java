package com.iteaj.iot.protocol;

import com.iteaj.iot.AbstractMessage;
import com.iteaj.iot.AbstractProtocol;
import com.iteaj.iot.server.ServerMessage;

/**
 * 此协议将不做任何处理
 */
public class NoneDealProtocol extends AbstractProtocol<AbstractMessage> {

    private static NoneDealProtocol instance;

    protected NoneDealProtocol(ServerMessage message) {
        this.requestMessage = message;
    }

    public static NoneDealProtocol getInstance(ServerMessage message) {
        if(instance != null) return instance;

        instance = new NoneDealProtocol(message);

        return instance;
    }


    @Override
    public CommonProtocolType protocolType() {
        return CommonProtocolType.NoneMap;
    }

    @Override
    public AbstractProtocol buildRequestMessage() {
        throw new UnsupportedOperationException("不支持此操作");
    }

    @Override
    public AbstractProtocol buildResponseMessage() {
        throw new UnsupportedOperationException("不支持此操作");
    }
}
