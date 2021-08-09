package com.iteaj.network.client;

import com.iteaj.network.Protocol;
import com.iteaj.network.ProtocolPreservable;
import com.iteaj.network.ProtocolType;

/**
 * create time: 2021/8/8
 *  客户端协议
 * @author iteaj
 * @since 1.0
 */
public interface ClientProtocol<M extends ClientMessage> extends Protocol {

    IotClient getIotClient();

    @Override
    M requestMessage();

    @Override
    M responseMessage();
}
