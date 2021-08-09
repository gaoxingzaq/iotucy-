package com.iteaj.network.server;

import com.iteaj.network.AbstractMessage;
import com.iteaj.network.AbstractProtocol;
import com.iteaj.network.message.UnParseBodyMessage;
import com.iteaj.network.protocol.socket.AbstractSocketProtocol;

/**
 * 用来声明此协议是一个服务端协议
 * @param <M>
 */
public abstract class AbstractServerProtocol<M extends ServerMessage> extends AbstractSocketProtocol<M> {

}
