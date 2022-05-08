package com.iteaj.iot.client.mqtt.gateway;

import com.alibaba.fastjson.JSONObject;
import com.iteaj.iot.client.mqtt.MqttClientException;
import com.iteaj.iot.client.mqtt.gateway.adapter.MqttGatewayJsonHandle;
import com.iteaj.iot.client.mqtt.message.MqttMessageHead;
import com.iteaj.iot.handle.proxy.ProtocolHandleInvocationHandler;
import com.iteaj.iot.handle.proxy.ProtocolProxyHandleMatcher;
import com.iteaj.iot.message.DefaultMessageBody;
import io.netty.handler.codec.mqtt.MqttQoS;

import java.lang.reflect.Proxy;

public class MqttGatewayProxyMatcher implements ProtocolProxyHandleMatcher {

    @Override
    public boolean matcher(Object target) {
        return target instanceof MqttGatewayHandle;
    }

    @Override
    public ProtocolHandleInvocationHandler invocationHandler(Object target) {
        return new ProtocolHandleInvocationHandler(target) {

            @Override
            protected Object proxyHandle(Object value, Object proxy) {
                final MqttGatewayConnectProperties properties = getTarget().getProperties(value);
                if(properties == null) {
                    throw new MqttClientException("请返回正确的mqtt配置[MqttGatewayConnectProperties]");
                }
                final MqttQoS qoS = properties.getQoS();
                final String topic = properties.getTopic();
                final MqttMessageHead mqttMessageHead = new MqttMessageHead(null);
                final MqttGatewayMessage gatewayMessage = new MqttGatewayMessage(mqttMessageHead, qoS, topic);

                /**
                 * 发布报文
                 */
                if(getTarget() instanceof MqttGatewayJsonHandle) {
                    final byte[] jsonBytes = JSONObject.toJSONBytes(value);
                    gatewayMessage.setBody(new DefaultMessageBody(jsonBytes));
                }

                // 异步发送
                if(getTarget().executor() != null) {
                    getTarget().executor().execute(() ->
                            new MqttGatewayProtocol(gatewayMessage).request(properties));
                } else {
                    new MqttGatewayProtocol(gatewayMessage).request(properties);
                }

                return value;
            }

            @Override
            public MqttGatewayHandle getTarget() {
                return (MqttGatewayHandle) super.getTarget();
            }
        };
    }

    @Override
    public int getOrder() {
        return 10000;
    }
}
