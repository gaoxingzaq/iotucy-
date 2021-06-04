package com.iteaj.network.server.protocol;

import com.iteaj.network.*;
import com.iteaj.network.business.BusinessFactory;
import com.iteaj.network.server.AbstractServerProtocol;

/**
 * @see AbstractServerProtocol 首先此协议是一个服务端协议
 * 其次此协议是由客户端主动请求服务端的协议
 * @param <M>
 */
public abstract class ClientInitiativeProtocol<M extends AbstractMessage> extends AbstractServerProtocol<M> {

    public ClientInitiativeProtocol(M requestMessage) {
        super(requestMessage, null);
    }

    @Override
    public AbstractProtocol exec(BusinessFactory factory) {
        return this.exec(factory.getProtocolHandle(getClass()));
    }

    /**
     * 执行设备请求业务
     * @param business 协议业务
     */
    @Override
    public AbstractProtocol exec(ProtocolHandle business) {
        //执行业务
        if(null != business) {
            business.business(this);
        } else {
            if(logger.isDebugEnabled()) {
                logger.debug("客户端主动请求 没有指定业务处理器 - 协议类型: {} - 协议描述: {} - 说明: 此协议将无业务处理"
                        , protocolType().getType(), desc());
            }
        }

        /**
         * 构建响应报文
         * 1. 有返回: 返回的报文将响应给设备
         * 2. 无返回: 将不响应设备
         */
        return buildResponseMessage();
    }

    /**
     * 构建响应报文
     * @see com.iteaj.network.server.handle.ProtocolBusinessHandler
     * @return
     */
    public ClientInitiativeProtocol buildResponseMessage() {
        //如果报文存在,清空重新构建
        if(null != responseMessage()) {
            responseMessage = null;
        }

        //对于客户端主动发起的请求,必须包含请求报文
        if(null == requestMessage()) {
            throw new IllegalStateException("不存在请求报文："+ requestMessage());
        }

        //创建响应报文
        responseMessage = doBuildResponseMessage();

        // 注意：如果没有返回响应报文, 则无需响应给客户端
        return responseMessage != null ? this : null;
    }

    /**
     * 构建响应客户端请求的报文
     * @return 响应报文  如果返回值为空 则不响应给客户端
     */
    protected abstract M doBuildResponseMessage();

    /**
     * 对请求平台的报文进行报文解析
     * @return
     */
    public ClientInitiativeProtocol buildRequestMessage() {
        doBuildRequestMessage(this.requestMessage());

        Message.MessageHead messageHead = this.requestMessage().getHead();
        if(logger.isDebugEnabled() && messageHead != null) {
            logger.debug("客户端主动协议 构建请求报文 - 设备编号: {} - 协议类型: {} - 报文: {}"
                    , protocolType(), getEquipCode(), messageHead.toString(), this.requestMessage());
        }

        return this;
    }

    /**
     * 解析构建客户端请求平台的报文
     * @param requestMessage
     */
    protected abstract void doBuildRequestMessage(M requestMessage);

    @Override
    public String desc() {
        return protocolType().getDesc();
    }

    @Override
    public abstract ProtocolType protocolType();

    @Override
    public String getEquipCode() {
        final String equipCode = super.getEquipCode();
        if(equipCode != null) {
            return equipCode;
        }

        return requestMessage().getHead().getEquipCode();
    }

}
