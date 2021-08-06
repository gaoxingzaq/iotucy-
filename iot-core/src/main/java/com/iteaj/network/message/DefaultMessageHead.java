package com.iteaj.network.message;

import com.iteaj.network.*;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;

/**
 * 默认报文头
 * @see Message
 */
public class DefaultMessageHead implements Message.MessageHead {

    @Nullable
    private byte[] message;

    /**
     * 设备编号
     */
    @NonNull
    private String equipCode;

    /**
     * 报文id
     * @see ProtocolPreservable#relationKey()
     */
    @Nullable
    private String messageId;

    /**
     * 协议类型, 用来区分各自的协议
     * @see Protocol#protocolType()
     * @see com.iteaj.network.ProtocolFactory#getProtocol(AbstractMessage) 通过此类型获取不同的协议
     */
    @NonNull
    private ProtocolType type;

    public DefaultMessageHead(byte[] message) {
        this.message = message;
    }

    public DefaultMessageHead(String equipCode, String messageId, ProtocolType type) {
        this(Message.EMPTY);
        this.type = type;
        this.equipCode = equipCode;
        this.messageId = messageId;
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
    public ProtocolType getTradeType() {
        return this.type;
    }

    @Override
    public byte[] getMessage() {
        return this.message;
    }

    public void setMessage(byte[] message) {
        this.message = message;
    }

    public void setType(ProtocolType type) {
        this.type = type;
    }

    public void setEquipCode(String equipCode) {
        this.equipCode = equipCode;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }
}
