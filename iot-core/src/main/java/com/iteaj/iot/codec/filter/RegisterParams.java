package com.iteaj.iot.codec.filter;

import com.iteaj.iot.FrameworkComponent;
import com.iteaj.iot.message.UnParseBodyMessage;
import io.netty.channel.Channel;
import io.netty.util.Attribute;
import io.netty.util.AttributeKey;

public class RegisterParams {

    private Channel channel;

    private UnParseBodyMessage message;

    private FrameworkComponent component;

    public RegisterParams(UnParseBodyMessage message, Channel channel, FrameworkComponent component) {
        this.channel = channel;
        this.message = message;
        this.component = component;
    }

    public <T> Attribute<T> getAttr(String name) {
        return channel.attr(AttributeKey.valueOf(name));
    }

    public <P> P getValue(AttributeKey<P> attr) {
        return channel.attr(attr).get();
    }

    public <C extends FrameworkComponent> C getComponent() {
        return (C) component;
    }

    public UnParseBodyMessage getMessage() {
        return message;
    }
}
