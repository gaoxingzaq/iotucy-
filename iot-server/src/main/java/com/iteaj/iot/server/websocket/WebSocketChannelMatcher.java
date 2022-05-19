package com.iteaj.iot.server.websocket;

import com.iteaj.iot.CoreConst;
import io.netty.channel.Channel;
import io.netty.channel.group.ChannelMatcher;
import io.netty.handler.codec.http.HttpRequest;

import java.util.function.BiFunction;

public class WebSocketChannelMatcher implements ChannelMatcher {

    private BiFunction<Channel, HttpRequest, Boolean> function;

    public WebSocketChannelMatcher(BiFunction<Channel, HttpRequest, Boolean> function) {
        this.function = function;
    }

    @Override
    public boolean matches(Channel channel) {
        return function.apply(channel, (HttpRequest) channel.attr(CoreConst.WEBSOCKET_REQ).get());
    }
}
