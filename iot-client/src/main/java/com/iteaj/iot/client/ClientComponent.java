package com.iteaj.iot.client;

import com.iteaj.network.*;
import com.iteaj.network.client.ClientMessage;
import org.springframework.beans.factory.InitializingBean;

public interface ClientComponent extends FrameworkComponent {

    /**
     * 短线重连时间(秒)
     * 如果值<=0, 则不进行重连
     * @see com.iteaj.iot.client.handle.ClientProtocolHandle
     */
    long getReconnectTime();

    IotClient getClient();

    @Override
    Class<? extends ClientMessage> messageClass();
}
