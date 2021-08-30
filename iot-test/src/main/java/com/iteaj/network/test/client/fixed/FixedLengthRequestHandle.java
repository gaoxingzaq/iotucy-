package com.iteaj.network.test.client.fixed;

import com.iteaj.network.client.ClientProtocolHandle;
import com.iteaj.network.test.TestProtocolType;
import com.iteaj.network.test.client.line.LineClientRequestProtocol;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
public class FixedLengthRequestHandle implements ClientProtocolHandle<FixedLengthRequestProtocol>, InitializingBean {

    @Autowired
    private ThreadPoolTaskScheduler scheduler;

    @Override
    public Object handle(FixedLengthRequestProtocol protocol) {
        return null;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        scheduler.scheduleAtFixedRate(() -> {
            FixedLengthClientMessage build = FixedLengthClientMessage.build("", TestProtocolType.CIReq);
            new FixedLengthRequestProtocol(build).request();
        }, Instant.now().plusSeconds(10), Duration.ofSeconds(30));
    }
}
