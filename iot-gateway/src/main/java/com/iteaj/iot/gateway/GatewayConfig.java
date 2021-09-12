package com.iteaj.iot.gateway;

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

//    private

    /**
     * 网关名称
     */
    private String name;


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

    @Override
    public String toString() {
        return "GatewayType{" +
                "code=" + code +
                ", name='" + name + '\'' +
                '}';
    }
}
