package com.iteaj.iot.client.proxy;

import com.alibaba.fastjson.JSONObject;
import com.iteaj.iot.client.protocol.ClientInitiativeProtocol;
import com.iteaj.network.protocol.CommonProtocolType;
import com.iteaj.network.proxy.ProxyClientMessage;
import com.iteaj.network.proxy.ProxyClientMessageUtil;
import com.iteaj.network.proxy.ProxyClientResponseBody;
import com.iteaj.network.utils.ByteUtil;

/**
 * 应用程序客户端和服务端通信的协议
 */
public class ProxyClientProtocol extends ClientInitiativeProtocol<ProxyClientMessage> {

    /**
     * 执行状态说明
     */
    private String reason;

    public ProxyClientProtocol(ProxyClientMessage requestMessage) {
        this.requestMessage = requestMessage;
    }

    @Override
    protected ProxyClientMessage doBuildRequestMessage() {
        // 使用默认的设备编号
        if(this.requestMessage.getHead().getEquipCode() == null) {
            ProxyClient iotClient = (ProxyClient) getIotClient();
            this.requestMessage.getHead().setEquipCode(iotClient.getDeviceSn());
        }

        return ProxyClientMessageUtil.encoder(this.requestMessage);
    }

    public static ProxyClientProtocol buildRequestProtocol(ProxyClientMessage message) {
        return new ProxyClientProtocol(message);
    }

    @Override
    public void doBuildResponseMessage(ProxyClientMessage message) {
        ProxyClientResponseBody body = (ProxyClientResponseBody)message.getBody();

        this.reason = body.getReason();
        this.setExecStatus(body.getStatus());
    }

    @Override
    public ProxyClientProtocol timeout(long timeout) {
        return (ProxyClientProtocol) super.timeout(timeout);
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
