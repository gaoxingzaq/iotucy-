package com.iteaj.network.proxy;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONType;

import java.util.HashMap;
import java.util.Map;

@JSONType(ignores = {"message", "length"})
public class ProxyClientJsonMessageBody implements ProxyClientMessageBody {

    private byte[] message;
    private String deviceSn;
    private String protocolType;
    private JSONObject data = new JSONObject();

    public ProxyClientJsonMessageBody() { }

    public ProxyClientJsonMessageBody(String deviceSn, String protocolType) {
        this.deviceSn = deviceSn;
        this.protocolType = protocolType;
    }

    public ProxyClientJsonMessageBody add(String key, Object value) {
        this.data.put(key, value);
        return this;
    }

    @Override
    public String getDeviceSn() {
        return this.deviceSn;
    }

    @Override
    public String getProtocolType() {
        return this.protocolType;
    }

    public void setDeviceSn(String deviceSn) {
        this.deviceSn = deviceSn;
    }

    public void setProtocolType(String protocolType) {
        this.protocolType = protocolType;
    }

    public Object value(String key) {
        return this.data.get(key);
    }

    @Override
    public byte[] getMessage() {
        return message;
    }

    public ProxyClientJsonMessageBody setMessage(byte[] message) {
        this.message = message;
        return this;
    }
}
