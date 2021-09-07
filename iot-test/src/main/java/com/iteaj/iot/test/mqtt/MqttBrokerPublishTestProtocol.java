package com.iteaj.iot.test.mqtt;

import cn.hutool.json.JSONUtil;
import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.client.protocol.ServerInitiativeProtocol;
import com.iteaj.iot.test.TestProtocolType;
import com.iteaj.iot.test.TestStatusHeader;

import java.nio.charset.StandardCharsets;

/**
 * mqtt Broker服务主动请求客户端协议
 */
public class MqttBrokerPublishTestProtocol extends ServerInitiativeProtocol<MqttClientTestMessage> {

    public MqttBrokerPublishTestProtocol(MqttClientTestMessage requestMessage) {
        super(requestMessage);
    }

    @Override
    protected void doBuildRequestMessage(MqttClientTestMessage requestMessage) {

    }

    @Override
    protected MqttClientTestMessage doBuildResponseMessage() {
        TestStatusHeader head = (TestStatusHeader) requestMessage().getHead();
        head.setResult(true);
        head.setType(TestProtocolType.CIReq);
        String headStr = JSONUtil.toJsonStr(head);
        head.setMessage(headStr.getBytes(StandardCharsets.UTF_8));

        return new MqttClientTestMessage(head, "broker");
    }

    @Override
    public ProtocolType protocolType() {
        return TestProtocolType.PIReq;
    }
}
