package com.iteaj.iot.server.dtu;

import com.iteaj.iot.config.ConnectProperties;
import com.iteaj.iot.server.ServerMessage;
import com.iteaj.iot.server.component.SimpleChannelDecoderComponent;

/**
 * Dtu 简单通道解码器
 * @see DtuMessageDecoder
 * @see DtuFirstDeviceSnPackageHandler dtu的第一包上报设备编号
 */
public abstract class SimpleChannelForDtuDecoderComponent<M extends ServerMessage> extends SimpleChannelDecoderComponent<M> implements DtuMessageDecoder<M> {

    public SimpleChannelForDtuDecoderComponent(ConnectProperties connectProperties) {
        super(connectProperties);
    }

}
