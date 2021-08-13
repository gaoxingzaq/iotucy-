package com.iteaj.network.client;

import com.iteaj.network.client.handle.MethodMeta;
import com.iteaj.network.proxy.ProxyServerMessage;

/**
 * create time: 2021/3/4
 *
 * @author iteaj
 * @since 1.0
 */
public interface ClientHandleFactory {

    MethodMeta getHandle(String tradeType);

    ParamResolver getResolver(Class<? extends ParamResolver> resolver);

    ClientProxySync getRelation(ProxyServerMessage message);
}
