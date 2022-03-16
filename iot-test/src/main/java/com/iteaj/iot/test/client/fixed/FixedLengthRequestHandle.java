package com.iteaj.iot.test.client.fixed;

import cn.hutool.core.util.RandomUtil;
import com.iteaj.iot.CoreConst;
import com.iteaj.iot.Message;
import com.iteaj.iot.client.ClientConnectProperties;
import com.iteaj.iot.client.ClientProtocolHandle;
import com.iteaj.iot.client.IotClient;
import com.iteaj.iot.client.IotClientBootstrap;
import com.iteaj.iot.client.codec.FixedLengthFrameClient;
import com.iteaj.iot.config.ConnectProperties;
import com.iteaj.iot.consts.ExecStatus;
import com.iteaj.iot.test.IotTestProperties;
import com.iteaj.iot.test.TestConst;
import com.iteaj.iot.test.TestProtocolType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ScheduledFuture;

public class FixedLengthRequestHandle implements ClientProtocolHandle<FixedLengthRequestProtocol>, InitializingBean {

    @Autowired
    private ThreadPoolTaskScheduler scheduler;
    @Autowired
    private FixedLengthClientComponent component;
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public Object handle(FixedLengthRequestProtocol protocol) {
        Message.MessageHead head = protocol.requestMessage().getHead();
        String equipCode = head.getEquipCode();
        String desc = "客户端测试";

        if(protocol.getExecStatus() == ExecStatus.success) {
            // 上线数量是值有发送过报文的客户端数量
            logger.info(TestConst.LOGGER_PROTOCOL_DESC+" - 上线数量：{}", component.getName()
                    , desc, equipCode, head.getMessageId(), "通过", protocol.getClientNum());
        } else {
            logger.warn(TestConst.LOGGER_PROTOCOL_DESC, component.getName()
                    , desc, equipCode, head.getMessageId(), "不通过(" + protocol.getExecStatus().desc + ")");
        }
        return null;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        scheduler.schedule(() -> {
            ConnectProperties config = component.getConfig();
            if(config instanceof IotTestProperties.TestConnectConfig) {
                int clientNum = ((IotTestProperties.TestConnectConfig) config).getNum();
                if(clientNum > 0) {
                    int spiltNum = 200;
                    do {
                        if(clientNum > spiltNum) {
                            clientNum = clientNum - spiltNum;
                        } else {
                            spiltNum = clientNum;
                            clientNum = 0;
                        }
                        for(int i=0; i< spiltNum; i++) {
                            ClientConnectProperties properties = new ClientConnectProperties();
                            BeanUtils.copyProperties(config, properties);
                            component.createNewClientAndConnect(properties);
                        }
                        try {
                            Thread.sleep(RandomUtil.randomInt(300, 1500));
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    } while (clientNum != 0);
                }
            }
        }, Instant.now().plusSeconds(18));

        // 定时发送报文
        ScheduledFuture<?> scheduledFuture = scheduler.scheduleAtFixedRate(() -> {
            List<IotClient> clients = component.clients();
            if (clients.isEmpty()) return;

            int i = RandomUtil.randomInt(0, clients.size());
            // 对于第三条从不发送报文, 用于测试断线重连
            if (clients.size() >= 2 && i == 2) {
                return;
            }

            FixedLengthFrameClient client = (FixedLengthFrameClient) clients.get(i);
            Long deviceSn = (Long)client.getChannel().attr(CoreConst.EQUIP_CODE).get();
            FixedLengthClientMessage build = FixedLengthClientMessage.build(deviceSn, TestProtocolType.CIReq);
            new FixedLengthRequestProtocol(build).request(client.getConfig());
        }, Instant.now().plusSeconds(30), Duration.ofSeconds(10));

        // 断线重连测试
        ScheduledFuture<?> scheduledFuture1 = scheduler.scheduleAtFixedRate(() -> {
            List<IotClient> clients = component.clients();
            if (clients.isEmpty()) return;

            int i = RandomUtil.randomInt(0, clients.size());
            if (clients.size() >= 2 && i == 2) {
                clients.get(i).disconnect(false); // 测试断线重连
            } else if (i == 5) {
                clients.get(i).disconnect(true); // 移除客户端
            }

        }, Instant.now().plusSeconds(35), Duration.ofSeconds(120));
    }
}
