package com.iteaj.network.client;

import com.iteaj.network.proxy.AppClientMessage;
import com.iteaj.network.client.handle.MethodMeta;

/**
 * create time: 2021/3/4
 *
 * @author iteaj
 * @since 1.0
 */
public interface ClientHandleFactory {

    MethodMeta getHandle(String tradeType);

    ParamResolver getResolver(Class<? extends ParamResolver> resolver);

    ClientRelation getRelation(AppClientMessage message);
}
