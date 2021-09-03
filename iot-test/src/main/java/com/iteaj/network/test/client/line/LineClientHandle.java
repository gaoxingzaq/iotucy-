package com.iteaj.network.test.client.line;

import com.iteaj.network.Message;
import com.iteaj.network.client.ClientProtocolHandle;
import com.iteaj.network.consts.ExecStatus;
import com.iteaj.network.test.TestConst;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
@ConditionalOnBean(LineClientComponent.class)
public class LineClientHandle implements InitializingBean, ClientProtocolHandle<LineClientRequestProtocol> {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private ThreadPoolTaskScheduler scheduler;
    @Autowired
    private LineClientComponent clientComponent;
    @Override
    public void afterPropertiesSet() throws Exception {
        scheduler.scheduleAtFixedRate(() -> {
            new LineClientRequestProtocol().request();
        }, Instant.now().plusSeconds(10), Duration.ofSeconds(30));
    }

    @Override
    public Object handle(LineClientRequestProtocol protocol) {
        Message.MessageHead head = protocol.responseMessage().getHead();
        String equipCode = head.getEquipCode();
        String desc = "客户端换行符解码组件测试";
        if(protocol.getExecStatus() == ExecStatus.success) {
            logger.info(TestConst.LOGGER_PROTOCOL_DESC, clientComponent.getName()
                    , desc, equipCode, head.getMessageId(), "通过");
        } else {
            logger.warn(TestConst.LOGGER_PROTOCOL_DESC, clientComponent.getName()
                    , desc, equipCode, head.getMessageId(), "不通过(" + protocol.getExecStatus().desc + ")");
        }

        return null;
    }
}
