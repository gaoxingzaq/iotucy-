package com.iteaj.iot.handle.proxy;

import com.iteaj.iot.Protocol;
import com.iteaj.iot.ProtocolHandle;

public interface ProtocolHandleProxy<T extends Protocol> extends ProtocolHandle<T> {

    /**
     * 过滤是否要执行代理
     * @param entity
     * @param proxy
     * @return true 执行代理  false不执行
     */
    default boolean filter(Object entity, Class<? extends ProtocolHandleProxy> proxy) {
        return true;
    }

    /**
     * 代理handle的异常处理
     * @param e
     * @throws HandleProxyException 如果抛出此异常会直接终止之后的代理调用
     */
    default void exceptionHandle(Object entity, Throwable e, Class<? extends ProtocolHandleProxy> proxy) throws HandleProxyException {

    }
}
