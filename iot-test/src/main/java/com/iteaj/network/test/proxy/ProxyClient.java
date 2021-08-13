package com.iteaj.network.test.proxy;

import com.iteaj.iot.client.proxy.ProxyClientProtocol;
import com.iteaj.network.proxy.ProxyClientJsonMessageBody;
import com.iteaj.network.proxy.ProxyClientMessage;
import com.iteaj.network.proxy.ProxyClientMessageHead;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
public class ProxyClient implements InitializingBean {

    @Autowired
    private ThreadPoolTaskScheduler scheduler;

    @Override
    public void afterPropertiesSet() throws Exception {
        scheduler.scheduleAtFixedRate(() -> {
            ProxyClientMessage message = new ProxyClientMessage(new ProxyClientMessageHead()
                    , new ProxyClientJsonMessageBody("123456", "ctrl.test"));

            new ProxyClientProtocol(message).request();
        }, Instant.now().plusSeconds(10), Duration.ofSeconds(10));
    }
}
