package com.iteaj.iot.client.protocol;

import com.iteaj.iot.AbstractProtocol;
import com.iteaj.iot.ProtocolException;
import com.iteaj.iot.ProtocolHandle;
import com.iteaj.iot.client.ClientMessage;
import com.iteaj.iot.client.ClientProtocolException;
import com.iteaj.iot.client.SocketClient;
import com.iteaj.iot.consts.ExecStatus;
import io.netty.channel.ChannelFuture;

import java.nio.channels.ClosedChannelException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * 同步的客户端主动协议
 * @param <C>
 */
public abstract class ClientInitiativeSyncProtocol<C extends ClientMessage> extends ClientInitiativeProtocol<C>{

    public ClientInitiativeSyncProtocol() {
        this.sync(3000); // 默认同步时间
    }

    /**
     * 平台主动向外发起请求
     */
    protected void sendRequest() throws ProtocolException {
        try {
            // 构建请求报文
            buildRequestMessage();

            /**
             * 获取对应的客户端 {@link #getClientKey()}
             */
            SocketClient client = getIotClient();
            if(client.getChannel() == null || !client.getChannel().isActive()) {
                this.setExecStatus(ExecStatus.offline).exec(getProtocolHandle());
                return;
            } else {
                // 检查是否会出现死锁
                syncDeadValidate(client);

                // 请求报文处理
                requestMessageHandle(client);
            }

            synchronized (client) {
                // 发起请求, 写出请求报文
                this.writeAndFlush(client);

                // 校验写报文状态
                if(getExecStatus() != ExecStatus.success) {
                    this.exec(getProtocolHandle()); return;
                }

                /**
                 * 是同步请求
                 */
                if(isSyncRequest()) {
                    // 如果发送成功等待报文响应
                    boolean await = getDownLatch().await(getTimeout(), TimeUnit.MILLISECONDS);
                    if(!await) { // 响应超时
                        this.execTimeoutHandle();
                    }

                    // 同步执行业务
                    this.exec(getProtocolHandle());
                } else if(!isRelation()) { // 既不是同步也不是异步, 直接执行业务
                    this.exec(getProtocolHandle());
                }
            }

        } catch (InterruptedException e) {
            throw new ClientProtocolException(e);
        } catch (ExecutionException e) {
            if(e.getCause() instanceof ClosedChannelException) {
                throw new ClientProtocolException("请求失败 - 连接关闭", e.getCause());
            } else {
                throw new ClientProtocolException("请求失败 - 知错误", e);
            }
        } catch (TimeoutException e) {
            throw new ClientProtocolException("请求失败 - 超时", e);
        }
    }

    @Override
    protected void requestMessageHandle(SocketClient client) {
        super.requestMessageHandle(client);

        if(this.requestMessage().getHead().getMessageId() == null) {
            this.requestMessage().getHead()
                    .setMessageId(requestMessage().getChannelId());
        }
    }

    @Override
    public ClientInitiativeSyncProtocol setExecStatus(ExecStatus execStatus) {
        return (ClientInitiativeSyncProtocol) super.setExecStatus(execStatus);
    }
}
