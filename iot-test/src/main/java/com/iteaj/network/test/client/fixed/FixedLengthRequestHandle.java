package com.iteaj.network.test.client.fixed;

import com.iteaj.iot.client.IotClientBootstrap;
import com.iteaj.network.Message;
import com.iteaj.network.client.ClientProtocolHandle;
import com.iteaj.network.client.IotClient;
import com.iteaj.network.config.ConnectProperties;
import com.iteaj.network.consts.ExecStatus;
import com.iteaj.network.test.IotTestProperties;
import com.iteaj.network.test.TestConst;
import com.iteaj.network.test.TestProtocolType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Collection;

@Component
@ConditionalOnBean(FixedLengthClientComponent.class)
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
        String desc = "固定长度解码组件测试";

        if(protocol.getExecStatus() == ExecStatus.success) {
            logger.info(TestConst.LOGGER_PROTOCOL_CON_DESC, component.getName()
                    , desc, protocol.getClientNum(), equipCode, head.getMessageId(), "通过");
        } else {
            logger.warn(TestConst.LOGGER_PROTOCOL_CON_DESC, component.getName()
                    , desc, protocol.getClientNum(), equipCode, head.getMessageId(), "不通过(" + protocol.getExecStatus().desc + ")");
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
                    for(int i=0; i< clientNum; i++) {
                        FixedLengthClient client = new FixedLengthClient(component, config);
                        client.init(IotClientBootstrap.clientGroup);
                        client.connect(status -> {
                            component.addClient(client.getDeviceSn() + "", client);
                        }, 0l);
                    }
                }
            }


        }, Instant.now().plusSeconds(20));
        scheduler.scheduleAtFixedRate(() -> {
            component.clients().forEach(item -> {
                FixedLengthClient client = (FixedLengthClient) item;
                FixedLengthClientMessage build = FixedLengthClientMessage.build(client.getDeviceSn(), TestProtocolType.CIReq);
                new FixedLengthRequestProtocol(build).request();
            });


        }, Instant.now().plusSeconds(30), Duration.ofSeconds(30));
    }
}
