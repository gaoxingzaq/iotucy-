package com.iteaj.network.server.component;

import com.iteaj.network.codec.SimpleChannelDecoderWrapper;
import com.iteaj.network.config.DeviceProperties;
import com.iteaj.network.message.UnParseBodyMessage;

public abstract class SimpleChannelDecoderComponent<M extends UnParseBodyMessage> extends IotTcpDecoderComponent<M> {

    public SimpleChannelDecoderComponent(DeviceProperties deviceProperties) {
        super(deviceProperties);
    }

    @Override
    public SimpleChannelDecoderWrapper getMessageDecoder() {
        return new SimpleChannelDecoderWrapper(this);
    }

}
