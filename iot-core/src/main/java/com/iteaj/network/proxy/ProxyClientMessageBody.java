package com.iteaj.network.proxy;

import com.iteaj.network.Message;

import java.beans.Transient;

public interface ProxyClientMessageBody extends Message.MessageBody {

    static ProxyClientJsonMessageBody jsonMessageBody() {
        return new ProxyClientJsonMessageBody();
    }

    static ProxyClientJsonMessageBody jsonMessageBody(String key, Object value) {
        return new ProxyClientJsonMessageBody().add(key, value);
    }

    /**
     * 代理设备编号
     * @return
     */
    String getDeviceSn();

    /**
     * 代理协议类型
     * @return
     */
    String getProtocolType();

    ProxyClientMessageBody setMessage(byte[] message);
}
