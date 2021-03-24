package com.iteaj.network.test.message;

import com.iteaj.network.message.DeviceMessageBody;

public class TMessageBody extends DeviceMessageBody {

    /**
     * 当前客户端数量
     */
    private int clientNum;

    /**
     * 当前服务器内存大小, 单位kb
     */
    private int memory;

    /**
     * 当前设备组件数量
     */
    private int component;

    /**
     * 客户端提交的内容
     */
    private String content;

    protected TMessageBody(byte[] message) {
        super(message);
    }

    protected TMessageBody(byte[] message, int clientNum, int memory, int component, String content) {
        super(message);
        this.clientNum = clientNum;
        this.memory = memory;
        this.component = component;
        this.content = content;
    }

    public static TMessageBody build(byte[] message) {
        return new TMessageBody(message, 0, 0, 0, "");
    }

    public int getClientNum() {
        return clientNum;
    }

    public TMessageBody setClientNum(int clientNum) {
        this.clientNum = clientNum;
        return this;
    }

    public int getMemory() {
        return memory;
    }

    public TMessageBody setMemory(int memory) {
        this.memory = memory;
        return this;
    }

    public int getComponent() {
        return component;
    }

    public TMessageBody setComponent(int component) {
        this.component = component;
        return this;
    }

    public String getContent() {
        return content;
    }

    public TMessageBody setContent(String content) {
        this.content = content;
        return this;
    }
}
