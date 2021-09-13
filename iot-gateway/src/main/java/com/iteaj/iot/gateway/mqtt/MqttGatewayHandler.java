package com.iteaj.iot.gateway.mqtt;

import com.iteaj.iot.IotServeBootstrap;
import com.iteaj.iot.SocketMessage;
import com.iteaj.iot.gateway.GatewayConfig;
import com.iteaj.iot.server.ServerComponent;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

/**
 * create time: 2021/9/12
 *  基于Mqtt协议实现的网关处理器
 * @author iteaj
 * @since 1.0
 */
@ChannelHandler.Sharable
public class MqttGatewayHandler extends SimpleChannelInboundHandler<SocketMessage> {

    public static MqttGatewayHandler INSTANCE = new MqttGatewayHandler();

    protected MqttGatewayHandler() { }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, SocketMessage msg) throws Exception {
        final ServerComponent component = IotServeBootstrap.getServerComponent(msg.getClass());
        if(component instanceof MqttGatewayComponent) {
            final GatewayConfig type = ((MqttGatewayComponent) component).getGatewayConfig();
            if(type != null) {

            }
        } else {
            throw new ClassCastException("组件["+component.getName()+"]必须是["+MqttGatewayComponent.class.getSimpleName()+"]类型");
        }
    }
}
