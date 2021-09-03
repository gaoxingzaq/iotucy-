package com.iteaj.iot.client.mqtt;

import com.iteaj.network.ConcurrentStorageManager;

import java.util.concurrent.atomic.AtomicInteger;

public class SimpleMessageIdManager extends ConcurrentStorageManager<Integer, MessageMapper> implements MessageIdManager{

    private AtomicInteger messageId = new AtomicInteger(1);

    @Override
    public synchronized int next() {
        int andIncrement = messageId.getAndIncrement();
        if(andIncrement >= 0xffff) {
            messageId.set(1);
        }

        return andIncrement;
    }
}
