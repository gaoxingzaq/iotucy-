package com.iteaj.iot.test.client.line;

import com.iteaj.iot.client.ClientProtocolHandle;
import com.iteaj.iot.consts.ExecStatus;
import com.iteaj.iot.test.IotTestHandle;
import com.iteaj.iot.test.ServerInfoUtil;
import com.iteaj.iot.test.TestConst;
import com.iteaj.iot.test.message.line.LineMessageHead;
import com.iteaj.iot.utils.UniqueIdGen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class LineClientHandle implements IotTestHandle, ClientProtocolHandle<LineClientRequestProtocol> {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private ScheduledExecutorService scheduler;
    @Autowired
    private LineClientComponent clientComponent;

    @Override
    public Object handle(LineClientRequestProtocol protocol) {
        String desc = "客户端测试";
        LineMessageHead messageHead = protocol.requestMessage().getHead();
        String equipCode = messageHead.getEquipCode();

        if(protocol.getExecStatus() == ExecStatus.success) {
            LineMessageHead head = protocol.responseMessage().getHead();
            logger.info(TestConst.LOGGER_PROTOCOL_DESC, clientComponent.getName()
                    , desc, equipCode, messageHead.getMessageId()
                    , ServerInfoUtil.compare(head.getPayload(), messageHead.getPayload()) ? "通过" : "不通过");
        } else {
            logger.warn(TestConst.LOGGER_PROTOCOL_DESC, clientComponent.getName()
                    , desc, equipCode, messageHead.getMessageId(), "失败(" + protocol.getExecStatus().desc + ")");
        }

        return null;
    }

    @Override
    public void start() {
        String deviceSn = "LTD:"+ UniqueIdGen.deviceSn();
        scheduler.scheduleAtFixedRate(() -> {
            new LineClientRequestProtocol(deviceSn).request();
        }, 10, 5, TimeUnit.SECONDS);
    }

    @Override
    public int getOrder() {
        return 10000 * 50;
    }
}
