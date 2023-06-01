package com.iteaj.iot.test.client.api;

import com.iteaj.iot.FrameworkManager;
import com.iteaj.iot.client.ClientConnectProperties;
import com.iteaj.iot.consts.ExecStatus;
import com.iteaj.iot.server.ServerComponent;
import com.iteaj.iot.test.IotTestHandle;
import com.iteaj.iot.test.IotTestProperties;
import com.iteaj.iot.test.server.api.ApiTestServerMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@ConditionalOnExpression("${iot.test.client:false}")
public class ApiTestHandle implements IotTestHandle {

    @Autowired
    private IotTestProperties properties;

    @Override
    public void start() throws Exception {
        System.out.println("-------------------------------------------- FrameworkManager Api测试 ---------------------------------------------");
        ClientConnectProperties connectProperties = new ClientConnectProperties(properties.getHost(), properties.getApiPort());
        ServerComponent serverComponent = FrameworkManager.getServerComponent(ApiTestServerMessage.class);
        if(serverComponent != null) {
            FrameworkManager.getInstance()
                    .register(new ApiTestClientComponent(connectProperties))
                    .start();

            new ApiStopTestProtocol().timeout(8000).request(protocol -> {
                if(protocol.getExecStatus() == ExecStatus.success) {
                    boolean close = FrameworkManager.getInstance().stop(ApiTestClientMessage.class);
                    if(close) {
                        FrameworkManager.getInstance().start(ApiTestClientMessage.class);
                    }
                } else {

                }
            });
        }

        TimeUnit.SECONDS.sleep(2);
    }

    @Override
    public int getOrder() {
        return 100;
    }
}
