package com.iteaj.iot.client.handle;

import com.iteaj.iot.client.ClientComponent;
import com.iteaj.iot.client.ClientRequestProtocol;
import com.iteaj.network.IotProtocolFactory;
import com.iteaj.network.Protocol;
import com.iteaj.network.ProtocolFactory;
import com.iteaj.network.client.AbstractClientProtocol;
import com.iteaj.network.client.ClientMessage;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;

public class ClientProtocolHandle extends SimpleChannelInboundHandler<ClientMessage> {

    private ClientComponent clientComponent;
    private Logger logger = LoggerFactory.getLogger(ClientProtocolHandle.class);

    public ClientProtocolHandle(ClientComponent clientComponent) {
        this.clientComponent = clientComponent;
        if(this.clientComponent == null) {
            throw new IllegalArgumentException("ClientProtocolHandle必填参数[ClientComponent]");
        }
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, ClientMessage msg) throws Exception {
        String componentName = clientComponent.name();
        String deviceSn = msg.getHead().getEquipCode();
        final IotProtocolFactory protocolFactory = clientComponent.protocolFactory();
        if(protocolFactory == null) {
            logger.error("客户端协议处理({}) 协议工厂不存在 - 设备编号: {} - 报文: {}", componentName, deviceSn, msg);
            return;
        }

        Protocol protocol = protocolFactory.getProtocol(msg);
        if(protocol == null) {
            String messageId = msg.getMessageId();
            logger.warn("客户端协议处理({}) 找不到协议(messageId={}) - 设备编号: {} - 报文: {}", componentName, messageId, deviceSn, msg);
            return;
        }

        if(protocol instanceof ClientRequestProtocol) {
            ((ClientRequestProtocol<ClientMessage>) protocol).buildResponseMessage(msg);
        } else {
            logger.error("客户端协议处理({}) 错误的协议 协议类型: {} - 说明: [{}]必须是[{}]的子类", componentName
                    , protocol.protocolType(), protocol.getClass().getSimpleName(), AbstractClientProtocol.class.getSimpleName());
        }
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        if(clientComponent.getReconnectTime() > 0) {
            ctx.channel().eventLoop().schedule(()-> clientComponent.nettyClient().doConnect()
                    , clientComponent.getReconnectTime(), TimeUnit.SECONDS);
        }
    }
}
