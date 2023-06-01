package com.iteaj.iot.test.server.api;

import com.iteaj.iot.FrameworkManager;
import com.iteaj.iot.IotThreadManager;
import com.iteaj.iot.server.ServerProtocolHandle;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class ApiServerStopTestProtocolHandle implements ServerProtocolHandle<ApiServerStopTestProtocol> {

    @Override
    public Object handle(ApiServerStopTestProtocol protocol) {
        IotThreadManager.instance().getExecutorService().schedule(() -> {
//            boolean stop = FrameworkManager.getInstance().stop(ApiTestServerMessage.class);
        }, 1, TimeUnit.SECONDS);
        return null;
    }
}
