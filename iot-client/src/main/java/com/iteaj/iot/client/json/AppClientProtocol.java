package com.iteaj.iot.client.json;

import com.iteaj.iot.client.protocol.ClientInitiativeProtocol;
import com.iteaj.network.protocol.CommonProtocolType;
import com.iteaj.network.proxy.AppClientMessage;
import com.iteaj.network.proxy.AppClientMessageHead;
import com.iteaj.network.proxy.AppClientResponseBody;
import com.iteaj.network.proxy.AppClientUtil;

/**
 * 应用程序客户端和服务端通信的协议
 */
public class AppClientProtocol extends ClientInitiativeProtocol<AppClientMessage> {

    /**
     * 执行状态说明
     */
    private String reason;

    protected AppClientProtocol(AppClientMessage message) {
        this.requestMessage = message;
    }

    @Override
    protected AppClientMessage doBuildRequestMessage() {
        if(getTimeout() > 0) { // 如果设置超时时间
            AppClientMessageHead head = this.requestMessage.getHead();
            head.setTimeout(this.getTimeout());
        }

        String toJSONString = AppClientUtil.buildByteMessage(this.requestMessage);

        if(logger.isDebugEnabled()) {
            logger.debug("应用客户端协议构建报文 - 报文: {}", toJSONString);
        }

        return this.requestMessage;
    }

    public static AppClientProtocol buildRequestProtocol(AppClientMessage message) {
        return new AppClientProtocol(message);
    }

    @Override
    public void doBuildResponseMessage(AppClientMessage message) {
        AppClientResponseBody body = (AppClientResponseBody)message.getBody();

        this.reason = body.getReason();
        this.setExecStatus(body.getStatus());
    }

    @Override
    public CommonProtocolType protocolType() {
        return CommonProtocolType.TCClint;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
