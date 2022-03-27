package com.iteaj.iot.test.client.breaker;

import com.iteaj.iot.client.SocketClient;
import com.iteaj.iot.client.TcpSocketClient;
import com.iteaj.iot.test.IotTestProperties;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.time.Duration;
import java.time.Instant;

public class BreakerDataHandle implements InitializingBean {

    private IotTestProperties.BreakerConnectConfig config;

    @Autowired
    private BreakerClientComponent component;

    @Autowired
    private ThreadPoolTaskScheduler scheduler;

    public BreakerDataHandle(IotTestProperties.BreakerConnectConfig config) {
        this.config = config;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        scheduler.execute(() -> {
            // 创建客户端
            int num = config.getNum();
            for (int i = 0; i < num; i++) {
                IotTestProperties.BreakerConnectConfig connectConfig = new IotTestProperties.BreakerConnectConfig();
                connectConfig.setPort(config.getPort());
                connectConfig.setHost(config.getHost());

                SocketClient socketClient = component.createNewClientAndConnect(connectConfig);
                // 每30秒发送一次数据
                scheduler.scheduleWithFixedDelay(new PushTask(socketClient, config.getCountOfPeer())
                        , Instant.now().plusSeconds(30), Duration.ofSeconds(30));
            }
        }, 10000);

    }

    public class PushTask implements Runnable {

        private int countOfPeer;
        private SocketClient socketClient;

        public PushTask(SocketClient socketClient, int countOfPeer) {
            this.countOfPeer = countOfPeer;
            this.socketClient = socketClient;
        }

        @Override
        public void run() {

            IotTestProperties.BreakerConnectConfig config = (IotTestProperties
                    .BreakerConnectConfig) socketClient.getConfig();

            for (int i = 0; i < this.countOfPeer; i++) {
                new DataPushProtocol(config.getDeviceSn()).request(config);
            }
        }
    }
}
