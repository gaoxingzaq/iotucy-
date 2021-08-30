package com.iteaj.network.server.component;

import com.iteaj.network.codec.adapter.SimpleChannelDecoderAdapter;
import com.iteaj.network.config.ConnectProperties;
import com.iteaj.network.server.ServerMessage;

public abstract class SimpleChannelDecoderComponent<M extends ServerMessage> extends SocketDecoderComponent<M> {

    public SimpleChannelDecoderComponent(ConnectProperties connectProperties) {
        super(connectProperties);
    }

    @Override
    public SimpleChannelDecoderAdapter getMessageDecoder() {
        return new SimpleChannelDecoderAdapter(this);
    }

}
