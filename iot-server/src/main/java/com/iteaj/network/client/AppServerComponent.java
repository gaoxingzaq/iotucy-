package com.iteaj.network.client;

import com.iteaj.network.AbstractProtocol;
import com.iteaj.network.client.app.AppClientMessage;
import com.iteaj.network.client.app.AppClientType;
import com.iteaj.network.client.app.AppClientUtil;
import com.iteaj.network.config.ConnectProperties;
import com.iteaj.network.consts.ExecStatus;
import com.iteaj.network.server.component.LengthFieldBasedFrameDecoderComponentAdapter;
import com.iteaj.network.server.protocol.ClientInitiativeProtocol;
import com.iteaj.network.server.protocol.HeartProtocol;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;

import java.net.InetSocketAddress;

public class AppServerComponent extends LengthFieldBasedFrameDecoderComponentAdapter<AppClientMessage> {

    public AppServerComponent(ConnectProperties connectProperties) {
        super(connectProperties, 1024 * 2048, 0, 4, 0, 4);
    }

    @Override
    public String getName() {
        return "应用客户端(Netty)";
    }

    @Override
    public AbstractProtocol getProtocol(AppClientMessage message) {
        if(message.getClientType() == AppClientType.App_Client_Heart) {
            return HeartProtocol.getInstance(message).buildRequestMessage();
        } else {
            try {
                ClientInitiativeProtocol requestProtocol = new AppServerProtocol(message).buildRequestMessage();
                /**
                 * 此处设置执行状态为 null, 为了判断是否需要直接响应客户端还是等待拿到设备报文之后在响应客户端
                 * @see AppServerProtocol#doBuildResponseMessage()
                 */
                requestProtocol.setExecStatus(null);
                return requestProtocol;
            } catch (Exception e) {
                ClientInitiativeProtocol requestMessage = new AppServerProtocol(message).setFailEx(e).buildRequestMessage();
                requestMessage.setExecStatus(ExecStatus.fail); // 设置执行状态未失败, 将直接响应失败状态给客户端

                // 构建响应报文
                return requestMessage;
            }
        }
    }

    @Override
    public String getDesc() {
        return "用于监听应用客户端连接请求";
    }

    @Override
    public AppClientMessage decode(ChannelHandlerContext ctx, ByteBuf in) throws Exception {
        InetSocketAddress socketAddress = (InetSocketAddress)ctx.channel().remoteAddress();
        String equipCode = socketAddress.getHostName()+":"+socketAddress.getPort();

        byte[] message = new byte[in.readableBytes()];
        in.readBytes(message);

        return AppClientUtil.buildClientRequestMessage(message, equipCode);
    }


}
