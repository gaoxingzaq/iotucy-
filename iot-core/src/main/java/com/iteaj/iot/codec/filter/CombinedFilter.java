package com.iteaj.iot.codec.filter;

import com.iteaj.iot.FrameworkComponent;

/**
 * 联合客户端注册以及解码过滤
 * @param <C>
 */
public interface CombinedFilter<C extends FrameworkComponent> extends ClientRegister<C>, DecoderFilter<C> {

    CombinedFilter DEFAULT = new CombinedFilter(){};

}
