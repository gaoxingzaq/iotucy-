package com.iteaj.iot.event;

import com.iteaj.iot.FrameworkComponent;
import com.iteaj.iot.event.ClientStatusEvent;
import com.iteaj.iot.event.StatusEventListener;

/**
 * 异步事件
 */
public interface AsyncStatusEventListener extends StatusEventListener<Object, FrameworkComponent> {

    @Override
    default void onEvent(ClientStatusEvent event) {
        StatusEventListener.super.onEvent(event);
    }
}
