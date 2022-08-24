package com.iteaj.iot.test.simulator;

import com.iteaj.iot.client.ClientComponent;
import com.iteaj.iot.client.IotClientBootstrap;
import com.iteaj.iot.config.ConnectProperties;
import com.iteaj.iot.simulator.SimulatorClientMessage;
import com.iteaj.iot.simulator.dtu.SimulatorDtuConnectProperties;
import com.iteaj.iot.simulator.dtu.SimulatorDtuProtocol;
import com.iteaj.iot.test.IotTestHandle;
import com.iteaj.iot.test.IotTestProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Component
@ConditionalOnExpression("${iot.test.dtu-start:false} and ${iot.test.server:false}")
public class DtuSimulatorTestHandle implements IotTestHandle {

    @Autowired
    private IotTestProperties testProperties;

    @Override
    public void start() throws Exception {
        System.out.println("------------------------------------------------ 开始DTU模拟测试 -----------------------------------------------------");
        ConnectProperties dtu = testProperties.getDtu();
        SimulatorDtuConnectProperties properties = new SimulatorDtuConnectProperties(testProperties.getServerHost(), dtu.getPort(), "test1")
                .setInterval(30).setHeartbeatMsg("test1").setHeartbeat(true).setRegister(true);


//        ClientComponent component = IotClientBootstrap.getClientComponent(SimulatorClientMessage.class);
        new SimulatorDtuProtocol("test".getBytes(StandardCharsets.UTF_8), properties).sync(10000).request(protocol -> {
            System.out.println();
        });

        TimeUnit.SECONDS.sleep(1);
    }

    @Override
    public int getOrder() {
        return 5050;
    }
}
