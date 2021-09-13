package com.iteaj.iot.gateway.server;

import com.iteaj.iot.FrameworkComponent;
import com.iteaj.iot.gateway.GatewayConfig;

/**
 * create time: 2021/9/12
 *  网关透传接口
 * @author iteaj
 * @since 1.0
 */
public interface GatewayComponent extends FrameworkComponent {

    /**
     * 返回网关类型, 将作为透传协议的类型字段
     * @see GatewayConfig#getCode() 每个网关类型类型码不能重复
     * @return
     */
    GatewayConfig getGatewayConfig();

}
