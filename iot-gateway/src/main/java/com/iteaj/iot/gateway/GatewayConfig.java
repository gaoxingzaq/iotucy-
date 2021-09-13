package com.iteaj.iot.gateway;

import com.iteaj.iot.server.protocol.ClientInitiativeProtocol;

/**
 * create time: 2021/9/12
 *  网关配置
 * @author iteaj
 * @since 1.0
 */
public class GatewayConfig {

    /**
     * 返回网关类型码, 将作为透传协议的类型字段
     * 每个网关类型码不能重复
     * @return
     */
    private short code;

    /**
     * 网关名称
     */
    private String name;

    /**
     * 是否交由业务处理器处理 默认：否
     * @see com.iteaj.iot.server.handle.ProtocolBusinessHandler
     *
     * 如果是false 则直接获取请求报文{@link ClientInitiativeProtocol#requestMessage()} 直接透传给被代理服务器
     * 如果是true 则交给业务处理器处理完成, 将拦截响应报文{@link ClientInitiativeProtocol#responseMessage()}然后直接透传给被代理服务器
     */
    private boolean handle;


    public GatewayConfig(short code) {
        this(code, "gateway[code=" + code + "]");
    }

    public GatewayConfig(short code, String name) {
        this.code = code;
        this.name = name;
    }

    public short getCode() {
        return code;
    }

    public GatewayConfig setCode(short code) {
        this.code = code;
        return this;
    }

    public String getName() {
        return name;
    }

    public GatewayConfig setName(String name) {
        this.name = name;
        return this;
    }

    public boolean isHandle() {
        return handle;
    }

    public GatewayConfig setHandle(boolean handle) {
        this.handle = handle;
        return this;
    }

    @Override
    public String toString() {
        return "GatewayType{" +
                "code=" + code +
                ", name='" + name + '\'' +
                '}';
    }
}
