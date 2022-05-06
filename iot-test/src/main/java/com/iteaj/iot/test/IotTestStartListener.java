package com.iteaj.iot.test;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;

import java.util.concurrent.TimeUnit;

public class IotTestStartListener implements ApplicationListener<ApplicationReadyEvent> {

    @Override
    public void onApplicationEvent(ApplicationReadyEvent applicationStartedEvent) {

        new Thread(() -> {
            applicationStartedEvent.getApplicationContext().getBeanFactory()
                    .getBeanProvider(IotTestHandle.class).orderedStream().forEach(item -> {
                try {
                    item.start();
                    System.out.println("\n");
                    TimeUnit.SECONDS.sleep(3);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }).start();
    }
}
