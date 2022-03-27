package com.iteaj.iot.test.client.breaker;

import com.iteaj.iot.client.SocketClient;
import com.iteaj.iot.client.TcpSocketClient;
import com.iteaj.iot.taos.DefaultTaosSqlManager;
import com.iteaj.iot.taos.TaosSqlManager;
import com.iteaj.iot.test.IotTestProperties;
import com.iteaj.iot.test.taos.TaosBreakerUsingStable;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class BreakerDataHandle implements InitializingBean {

    @Autowired
    private IotTestProperties properties;

    private IotTestProperties.BreakerConnectConfig config;

    @Autowired
    private BreakerClientComponent component;

    @Autowired
    private ThreadPoolTaskScheduler scheduler;

    @Autowired
    private TaosSqlManager taosSqlManager;

    public BreakerDataHandle(IotTestProperties.BreakerConnectConfig config) {
        this.config = config;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        scheduler.execute(() -> {
            // 创建客户端
            int num = config.getNum();
            List<Object> usingStables = new ArrayList<>();
            for (int i = 0; i < num; i++) {
                IotTestProperties.BreakerConnectConfig connectConfig = new IotTestProperties.BreakerConnectConfig();
                connectConfig.setPort(config.getPort());
                connectConfig.setHost(config.getHost());

                usingStables.add(new TaosBreakerUsingStable(connectConfig.getDeviceSn()));
                SocketClient socketClient = component.createNewClientAndConnect(connectConfig);

                // 每30秒发送一次数据
                scheduler.scheduleWithFixedDelay(new PushTask(socketClient, config.getCountOfPeer())
                        , Instant.now().plusSeconds(20), Duration.ofSeconds(60));
            }

            // 如果启用taos测试, 则创建超级表
            if(properties.isTaosStart()) {
                taosSqlManager.batchUpdate(TaosBreakerUsingStable.class, usingStables);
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

            try {
                IotTestProperties.BreakerConnectConfig config = (IotTestProperties
                        .BreakerConnectConfig) socketClient.getConfig();

                for (int i = 0; i < this.countOfPeer; i++) {
                    TimeUnit.MILLISECONDS.sleep(10);
                    new DataPushProtocol(config.getDeviceSn()).request(config);
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
