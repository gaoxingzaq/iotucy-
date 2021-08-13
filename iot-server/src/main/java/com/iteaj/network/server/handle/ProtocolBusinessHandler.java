package com.iteaj.network.server.handle;

import com.iteaj.network.*;
import com.iteaj.network.business.BusinessFactory;
import com.iteaj.network.client.ClientProxyServerProtocol;
import com.iteaj.network.event.ExceptionEvent;
import com.iteaj.network.event.ExceptionEventListener;
import com.iteaj.network.message.UnParseBodyMessage;
import com.iteaj.network.server.ServerComponent;
import com.iteaj.network.server.ServerComponentFactory;
import com.iteaj.network.server.ServerSocketProtocol;
import com.iteaj.network.server.protocol.ClientInitiativeProtocol;
import com.iteaj.network.protocol.NoneDealProtocol;
import com.iteaj.network.server.protocol.HeartProtocol;
import com.iteaj.network.server.protocol.ServerInitiativeProtocol;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetSocketAddress;

/**
 * <p>协议的业务处理 handler</p>
 * 必须放在netty的最后一个Handler
 * @see io.netty.channel.ChannelPipeline#addLast(ChannelHandler...)
 * Create Date By 2020-09-06
 * @author iteaj
 * @since 1.7
 */
@ChannelHandler.Sharable
public class ProtocolBusinessHandler extends SimpleChannelInboundHandler<UnParseBodyMessage> {

    private BusinessFactory businessFactory;//业务工厂
    private ServerComponentFactory componentFactory; //组件工厂
    private Logger logger = LoggerFactory.getLogger(getClass());

    public ProtocolBusinessHandler(ServerComponentFactory componentFactory, BusinessFactory businessFactory) {
        this.componentFactory = componentFactory;
        this.businessFactory = businessFactory;
    }

    /**
     * 设备协议的业务处理
     * @param ctx
     * @param msg
     * @throws Exception
     */
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, UnParseBodyMessage msg) throws Exception {

        ServerComponent serverComponent = componentFactory.getByClass(msg.getClass());
        if(serverComponent == null) {
            logger.error("没有与报文类型: {} 对应的服务组件", msg.getClass());
            return;
        }

        /**
         *  1. 获取此次请求指定的协议, 通过协议工厂
         *  2. 执行协议动作
         */
        Message.MessageHead head = msg.getHead();
        try {
            AbstractProtocol protocol = serverComponent.protocolFactory().getProtocol(msg);
            // 心跳协议不做任何处理, 只做日志记录
            if(protocol instanceof HeartProtocol) {
                ((HeartProtocol) protocol).setServerComponent(serverComponent).buildRequestMessage();
                return;
            }

            if(protocol instanceof ServerSocketProtocol){
                // 服务端主动请求客户端 客户端的响应报文
                if(protocol instanceof ServerInitiativeProtocol) {
                    protocol.setResponseMessage(msg).buildResponseMessage();

                    // 客户端主动向服务端发起的请求
                } else if(protocol instanceof ClientInitiativeProtocol) {
                    protocol.buildRequestMessage();
                }

                if(protocol instanceof BusinessAction) {
                    AbstractProtocol exec = ((BusinessAction)protocol).exec(businessFactory);

                    /**
                     * 如果报文是设备主动发起请求的报文, 如果执行业务之后有返回响应报文, 则需要写出响应报文到客户端
                     */
                    if(exec instanceof ClientInitiativeProtocol) {
                        writeProtocol(ctx, exec);
                        return;
                    }
                }

            } else if(protocol instanceof NoneDealProtocol) {
                return;
            } else {
                if(logger.isWarnEnabled()) {
                    logger.warn("描述：找不到指定协议 - 协议类型：{} - 设备编号：{} - messageId: {}"
                            , head.getTradeType(), head.getEquipCode(), head.getMessageId());
                }
            }
        } catch (Exception e) {
            logger.error("协议业务处理({}) 处理失败 - 设备编号：{} - 协议类型：{}"
                    , serverComponent.getName(), head.getEquipCode(), head.getTradeType());

            this.exceptionCaught(ctx, new ProtocolException("协议业务处理失败", head.getTradeType()));
        }
    }

    private void writeProtocol(ChannelHandlerContext ctx, AbstractProtocol exec) {
        final Message.MessageHead responseHead = exec.responseMessage().getHead();

        String desc = exec instanceof ClientProxyServerProtocol ? "平台响应应用客户端" : "平台响应设备客户端";

        ctx.writeAndFlush(exec).addListener((ChannelFutureListener) future -> {
            String msg1 = future.isSuccess() ? "成功" : "失败";
            if (logger.isDebugEnabled()) {
                logger.debug("{}({}) HASH: {} - 协议类型: {} - 设备编号: {} - 响应报文: {}", desc, msg1, hashCode()
                        , responseHead.getTradeType(), responseHead.getEquipCode(), exec.responseMessage());
            }
        });
    }


    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        Object o = ctx.channel().attr(CoreConst.EQUIP_CODE).get();
        String equipCode = o == null ? null : (String) o;

        InetSocketAddress address = (InetSocketAddress)ctx.channel().localAddress();
        final ServerComponent serverComponent = componentFactory.getByPort(address.getPort());

        logger.error("协议异常({}) - 设备编号: {} - 错误信息: {} - 处理方式：已发送异常事件[{}], 创建监听器[{}]用于监听异常事件"
                , serverComponent.getName(), equipCode, cause.getMessage(),
                ExceptionEvent.class.getSimpleName(), ExceptionEventListener.class.getSimpleName());

        IotServeBootstrap.publishApplicationEvent(new ExceptionEvent(cause, equipCode));
    }
}
