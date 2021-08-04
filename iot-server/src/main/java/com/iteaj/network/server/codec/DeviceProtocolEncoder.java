package com.iteaj.network.server.codec;

import com.iteaj.network.*;
import com.iteaj.network.client.AppClientSync;
import com.iteaj.network.event.ExceptionEvent;
import com.iteaj.network.server.AbstractServerProtocol;
import com.iteaj.network.server.DeviceServerComponent;
import com.iteaj.network.server.ServerComponentFactory;
import com.iteaj.network.server.protocol.ClientInitiativeProtocol;
import com.iteaj.network.server.protocol.DeviceRequestProtocol;
import com.iteaj.network.server.protocol.PlatformRequestProtocol;
import com.iteaj.network.server.protocol.ServerInitiativeProtocol;
import com.iteaj.network.utils.ByteUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Create Date By 2017-09-08
 *  平台协议编码器, 线程安全
 * @author iteaj
 * @since 1.7
 */
@ChannelHandler.Sharable
public class DeviceProtocolEncoder extends MessageToMessageEncoder<AbstractServerProtocol> {

    /**
     * 存储消息id和协议的映射关系
     * @see Protocol 协议
     */
    private ServerComponentFactory componentFactory;
    private Logger logger = LoggerFactory.getLogger(DeviceProtocolEncoder.class);

    public DeviceProtocolEncoder(ServerComponentFactory componentFactory) {
        this.componentFactory = componentFactory;
    }

    @Override
    protected void encode(ChannelHandlerContext ctx, AbstractServerProtocol protocol, List<Object> out) throws Exception {

        try {
            //平台主动请求的则写出请求报文
            if(protocol instanceof AppClientSync) {
                AbstractMessage requestMessage = protocol.requestMessage();

                //如果需要保存映射关系,用relationKey作为关联映射
                if(((AppClientSync<?>) protocol).isRelation()){
                    final long timeout = ((AppClientSync<?>) protocol).getTimeout();

                    DeviceServerComponent serverComponent = (DeviceServerComponent) componentFactory.getByClass(requestMessage.getClass());
                    serverComponent.protocolTimeoutStorage().add((String) ((AppClientSync<?>) protocol).relationKey(), protocol, timeout);
                }

                AbstractMessage message = requestMessage.build();
                if(logger.isDebugEnabled()) {
                    Message.MessageHead head = message.getHead();
                    logger.debug("报文编码 平台请求客户端 设备编号：{} - messageId: {} - 报文HEX: {}"
                            , head.getEquipCode(), head.getMessageId(), message);
                }

                out.add(Unpooled.wrappedBuffer(message.getMessage()));

                //如果是设备请求的则写出响应报文
            } else if(protocol instanceof ClientInitiativeProtocol ||
                    protocol instanceof DeviceRequestProtocol) {

                Message message = protocol.responseMessage().build();
                if(logger.isDebugEnabled()) {
                    Message.MessageHead head = message.getHead();
                    logger.debug("报文编码 平台响应客户端 设备编号：{} - messageId: {}, 报文HEX: {}"
                            , head.getEquipCode(), head.getMessageId(), message);
                }
                out.add(Unpooled.wrappedBuffer(message.getMessage()));
            } else if(protocol instanceof CommonWriteProtocol){
                Message message = protocol.responseMessage();
                out.add(Unpooled.wrappedBuffer(message.getMessage()));
            }
        } catch (Exception exception) {
            logger.error("报文编码 编码异常({}) - 设备编号：{} - 协议类型：{} - 已发送异常事件[ExceptionEvent]", exception.getCause()
                    , protocol.getEquipCode(), protocol.protocolType(), exception);
            IotServeBootstrap.publishApplicationEvent(new ExceptionEvent(exception, protocol.getEquipCode()));
        }

    }
}
