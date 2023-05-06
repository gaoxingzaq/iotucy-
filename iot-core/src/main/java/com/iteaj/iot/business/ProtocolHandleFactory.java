package com.iteaj.iot.business;

import com.iteaj.iot.Protocol;
import com.iteaj.iot.ProtocolException;
import com.iteaj.iot.ProtocolHandle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Modifier;
import java.util.HashMap;

/**
 * <p>业务工厂</p>
 * 通过协议类型获取对应的协议业务
 * Create Date By 2020-09-21
 * @author iteaj
 * @since 1.8
 */
public class ProtocolHandleFactory<T extends ProtocolHandle> {

    private Logger logger = LoggerFactory.getLogger(getClass());
    private HashMap<Class<? extends Protocol>, T> mapper = new HashMap<>(64);

    /**
     * 通过协议类型获取对应的协议业务
     * @param protocolClazz
     * @return
     */
    public T getHandle(Class<? extends Protocol> protocolClazz){
        return mapper.get(protocolClazz);
    }

    public void register(T handle) {
        this.register(handle.protocolClass(), handle);
    }

    public void register(Class<? extends Protocol> type, T handle) {
        if (null == type) {
            logger.error("注册协议处理器失败 请指定对应的协议类型(泛型)<T> - 业务类型：{}<T> - 说明: 必须指定泛型T", handle.getClass().getSimpleName());
            throw new ProtocolException("["+handle.getClass().getSimpleName()+"]未指定协议业务对应的协议类型<T>, 必须指定泛型T");
        }

        // 协议类型不能是抽象类和接口
        int modifiers = type.getModifiers();
        if(Modifier.isAbstract(modifiers) || Modifier.isInterface(modifiers)) {
            logger.error("注册协议处理器失败 错误的协议类型(不能是抽象类和接口)[{}] - 业务类型：{}<T> 业务对象只能注册到具体的实现协议, 必须指定泛型T "
                    , type.getSimpleName(), handle.getClass().getSimpleName());
            throw new ProtocolException("错误的协议类型(不能是抽象类和接口)["+type.getName()+"]");
        }

        if(mapper.containsKey(type)) {
            T t = mapper.get(type);
            logger.error("注册协议处理器失败 此协议[{}]已经包含了业务[{}] - 一个协议只能对应一个协议业务对象", type.getName(), t.getClass().getName());
            throw new ProtocolException("此协议["+type.getName()+"]已经包含了业务["+t.getClass().getName()+"], 一个协议只能对应一个协议业务对象");
        }

        mapper.put(type, handle);
        if(logger.isDebugEnabled()) {
            logger.debug("注册协议处理器 协议类型[{}] -> 业务类型[{}<{}>]", type.getSimpleName(), handle.getClass().getSimpleName(), type.getSimpleName());
        }
    }
}
