package com.iteaj.network.proxy;

import com.alibaba.fastjson.annotation.JSONType;
import com.iteaj.network.Message;
import org.springframework.util.StringUtils;

import java.beans.Transient;
import java.util.UUID;

@JSONType(ignores = {"message", "length"})
public class ProxyClientMessageHead implements Message.MessageHead {

    private byte[] message;

    /**
     * 调用客户端的超时时间(ms)
     * 0 使用设备协议默认时间
     * -1 不等待直接返回
     */
    private long timeout;

    /**
     * 客户端编号
     */
    private String equipCode;

    private String messageId;

    private ProxyClientType tradeType;

    public ProxyClientMessageHead() {
        this(0);
    }

    public ProxyClientMessageHead(long timeout) {
        this(ProxyClientType.Proxy_Client_Server, null, null, timeout);
    }

    public ProxyClientMessageHead(long timeout, String equipCode) {
        this(ProxyClientType.Proxy_Client_Server, equipCode, null, timeout);
    }

    public ProxyClientMessageHead(ProxyClientType tradeType, String equipCode) {
        this(tradeType, equipCode, null);
    }

    public ProxyClientMessageHead(ProxyClientType tradeType, String equipCode, String messageId) {
        this(tradeType, equipCode, messageId, 0);
    }

    public ProxyClientMessageHead(ProxyClientType tradeType, String equipCode, String messageId, long timeout) {
        this.timeout = timeout;
        this.equipCode = equipCode;
        this.messageId = messageId;
        this.tradeType = tradeType;

        if(!StringUtils.hasText(messageId)) {
            this.messageId = UUID.randomUUID().toString();
        }
    }

    @Override
    public String getEquipCode() {
        return this.equipCode;
    }

    @Override
    public String getMessageId() {
        return this.messageId;
    }

    @Override
    public ProxyClientType getTradeType() {
        return this.tradeType;
    }


    @Override
    @Transient
    public byte[] getMessage() {
        return this.message;
    }

    @Override
    @Transient
    public int getLength() {
        return this.getMessage().length;
    }

    public void setMessage(byte[] message) {
        this.message = message;
    }

    public void setEquipCode(String equipCode) {
        this.equipCode = equipCode;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public void setTradeType(ProxyClientType tradeType) {
        this.tradeType = tradeType;
    }

    public long getTimeout() {
        return timeout;
    }

    public ProxyClientMessageHead setTimeout(long timeout) {
        this.timeout = timeout;
        return this;
    }

    public boolean isWaiting() {
        return timeout != -1;
    }

    @Override
    public String toString() {
        return "ProxyClientMessageHead{" +
                "timeout=" + timeout +
                ", equipCode='" + equipCode + '\'' +
                ", messageId='" + messageId + '\'' +
                ", tradeType=" + tradeType +
                '}';
    }
}
