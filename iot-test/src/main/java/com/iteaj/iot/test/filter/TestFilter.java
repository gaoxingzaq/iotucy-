package com.iteaj.iot.test.filter;

import com.iteaj.iot.Message;
import com.iteaj.iot.codec.filter.CombinedFilter;
import com.iteaj.iot.server.websocket.impl.DefaultWebSocketServerComponent;
import com.iteaj.iot.test.server.breaker.BreakerServerComponent;
import io.netty.channel.Channel;
import org.springframework.stereotype.Component;

@Component
public class TestFilter implements CombinedFilter<DefaultWebSocketServerComponent> {

    @Override
    public boolean isActivation(Channel channel, DefaultWebSocketServerComponent component) {
        return CombinedFilter.super.isActivation(channel, component);
    }

    @Override
    public Message.MessageHead register(Message.MessageHead head, String equipCode
            , Channel channel, DefaultWebSocketServerComponent component) {
        return CombinedFilter.super.register(head, equipCode, channel, component);
    }
}
