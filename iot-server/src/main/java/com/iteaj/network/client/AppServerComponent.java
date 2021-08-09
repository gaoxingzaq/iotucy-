package com.iteaj.network.client;

import com.iteaj.network.AbstractProtocol;
import com.iteaj.network.config.ConnectProperties;
import com.iteaj.network.consts.ExecStatus;
import com.iteaj.network.proxy.AppClientType;
import com.iteaj.network.server.component.LengthFieldBasedFrameDecoderComponentAdapter;
import com.iteaj.network.server.protocol.ClientInitiativeProtocol;
import com.iteaj.network.server.protocol.HeartProtocol;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;

import java.net.InetSocketAddress;

public class AppServerComponent extends LengthFieldBasedFrameDecoderComponentAdapter<ProxyServerMessage> {

    public AppServerComponent(ConnectProperties connectProperties) {
        super(connectProperties, 1024 * 2048, 0, 4, 0, 4);
    }

    @Override
    public String getName() {
        return "应用客户端(Netty)";
    }

    @Override
    public AbstractProtocol getProtocol(ProxyServerMessage message) {
        if(message.getType() == AppClientType.App_Client_Heart) {
            return HeartProtocol.getInstance(message);
        } else {
            try {
                AppServerProtocol requestProtocol = new AppServerProtocol(message);

                /**
                 * 此处设置执行状态为 null, 为了判断是否需要直接响应客户端还是等待拿到设备报文之后在响应客户端
                 * @see AppServerProtocol#doBuildResponseMessage()
                 */
                return requestProtocol.setExecStatus(null);
            } catch (Exception e) {
                AppServerProtocol requestProtocol = new AppServerProtocol(message).setFailEx(e);

                // 设置执行状态未失败, 将直接响应失败状态给客户端
                return requestProtocol.setExecStatus(ExecStatus.fail);
            }
        }
    }

    @Override
    public String getDesc() {
        return "用于监听应用客户端连接请求";
    }

    @Override
    public ProxyServerMessage decode(ChannelHandlerContext ctx, ByteBuf in) throws Exception {
        InetSocketAddress socketAddress = (InetSocketAddress)ctx.channel().remoteAddress();
        String equipCode = socketAddress.getHostName()+":"+socketAddress.getPort();

        byte[] message = new byte[in.readableBytes()];
        in.readBytes(message);

        return new ProxyServerMessage(message);
    }


}
