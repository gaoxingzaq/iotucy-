package com.iteaj.network.protocol.socket;

import com.iteaj.network.AbstractMessage;
import com.iteaj.network.AbstractProtocol;
import com.iteaj.network.BusinessAction;

/**
 * create time: 2021/8/8
 *  用来声明此协议是一个socket协议 如：tcp, udp, smtp等
 * @author iteaj
 * @since 1.0
 */
public abstract class AbstractSocketProtocol<M extends AbstractMessage>
        extends AbstractProtocol<M> implements BusinessAction {

}
