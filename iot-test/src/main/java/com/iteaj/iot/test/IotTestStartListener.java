package com.iteaj.iot.test;

import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.util.CollectionUtils;

import java.util.Map;

public class IotTestStartListener implements ApplicationListener<ApplicationStartedEvent> {

    @Override
    public void onApplicationEvent(ApplicationStartedEvent applicationStartedEvent) {
        final Map<String, IotTestHandle> beans = applicationStartedEvent.getApplicationContext().getBeansOfType(IotTestHandle.class);
        if(CollectionUtils.isEmpty(beans)) return;

        new Thread(() -> beans.values().forEach(item -> {
            try {
                item.start();
            } catch (Exception e) {
                e.printStackTrace();
            }
        })).start();
    }
}
