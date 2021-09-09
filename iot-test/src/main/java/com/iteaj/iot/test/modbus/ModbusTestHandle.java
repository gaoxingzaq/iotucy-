package com.iteaj.iot.test.modbus;

import com.iteaj.iot.client.ClientProtocolHandle;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.time.Duration;
import java.time.Instant;

public class ModbusTestHandle implements ClientProtocolHandle<ModbusStatusProtocol>, InitializingBean {

    @Autowired
    private ThreadPoolTaskScheduler scheduler;

    @Override
    public Object handle(ModbusStatusProtocol protocol) {
        return null;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        scheduler.scheduleAtFixedRate(() -> {
            new ModbusStatusProtocol().request();
        }, Instant.now().plusSeconds(10), Duration.ofSeconds(10));
    }
}
