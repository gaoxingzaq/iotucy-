package com.iteaj.iot.client.mqtt;

import com.iteaj.network.StorageManager;

public interface MessageIdManager extends StorageManager<Integer, MessageMapper> {

    /**
     * 获取下一个messageId
     * @return
     */
    int next();

}
