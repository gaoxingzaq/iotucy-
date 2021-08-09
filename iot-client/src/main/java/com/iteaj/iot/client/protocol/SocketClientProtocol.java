package com.iteaj.iot.client.protocol;

import com.iteaj.iot.client.IotClientBootstrap;
import com.iteaj.iot.client.SocketClient;
import com.iteaj.iot.client.tcp.TcpClientProtocol;
import com.iteaj.network.AbstractProtocol;
import com.iteaj.network.FreeProtocolHandle;
import com.iteaj.network.ProtocolException;
import com.iteaj.network.ProtocolHandle;
import com.iteaj.network.business.BusinessFactory;
import com.iteaj.network.client.AbstractClientProtocol;
import com.iteaj.network.client.ClientMessage;
import com.iteaj.network.client.ClientProtocolHandle;
import com.iteaj.network.consts.ExecStatus;
import io.netty.channel.ChannelFuture;

import java.nio.channels.ClosedChannelException;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * create time: 2021/8/6
 *
 * @author iteaj
 * @since 1.0
 */
public abstract class SocketClientProtocol<C extends ClientMessage> extends AbstractClientProtocol<C> {
    private long timeout = 10; // 超时时间, 默认10秒
    private FreeProtocolHandle freeProtocolHandle; // 自定义协议处理器
    private ClientProtocolHandle defaultProtocolHandle; // 默认协议处理器

    @Override
    public C requestMessage() {
        return super.requestMessage();
    }

    @Override
    public C responseMessage() {
        return super.responseMessage();
    }

    @Override
    public AbstractProtocol exec(BusinessFactory factory) {
        ProtocolHandle protocolService = getFreeProtocolHandle();
        if(protocolService == null) {
            protocolService = factory.getProtocolHandle(getClass());
        }

        return this.exec(protocolService);
    }

    @Override
    public AbstractProtocol exec(ProtocolHandle business) {
        try {
            if(business != null) {
                business.handle(this);
            }
        } catch (Exception exception) {
            logger.error("执行业务异常： {}", exception.getMessage(), exception);
        } finally {

            //如果是同步调用必须释放锁
            releaseLock();

            return null;
        }
    }

    @Override
    public SocketClientProtocol buildRequestMessage() {
        this.requestMessage = doBuildRequestMessage();

        if(this.requestMessage == null) {
            throw new ProtocolException("构建请求报文失败");
        }

        if(this.requestMessage().getHead() == null || this.requestMessage().getBody() == null) {
            throw new ProtocolException("错误的请求报文, 没有设置[MessageHead] or [MessageBody]");
        }

        return this;
    }

    protected abstract C doBuildRequestMessage();

    /**
     * 平台主动向外发起请求
     * @return 只有在同步的时候{@link #sync(long)}会返回对象, 如果是异步返回 Null
     */
    protected <T extends TcpClientProtocol> T sendRequest() throws ProtocolException {
        try {
            // 构建报文
            buildRequestMessage();

            SocketClient client = getIotClient();
            ChannelFuture request = client.writeAndFlush(this);

            if(request != null) {
                if(getTimeout() > 0) {
                    request.get(getTimeout(), TimeUnit.SECONDS); // 此处用来等待报文发送成功
                }
            } else {
                throw new ProtocolException("请求失败");
            }

            /**
             * 是同步请求
             */
            if(isSyncRequest()) {

                boolean await = getDownLatch().await(getTimeout(), TimeUnit.SECONDS);// 如果发送成功等待报文响应

                if(!await) {
                    setExecStatus(ExecStatus.timeout);
                }

                return (T) this;
            }

        } catch (InterruptedException e) {
            throw new ProtocolException("同步中断", e);
        } catch (ExecutionException e) {
            if(e.getCause() instanceof ClosedChannelException) {
                throw new ProtocolException("连接异常, 通道关闭", e.getCause());
            } else {
                throw new ProtocolException("请求失败", e);
            }
        } catch (TimeoutException e) {
            throw new ProtocolException("网络异常, 请求超时", e);
        }

        return null; // 只有同步请求的时候才有返回值
    }

    /**
     * 平台主动发起请求
     * @param handle 需要处理的业务
     * @return 只有在同步的时候{@link #sync(long)}会返回对象, 如果是异步返回 Null
     */
    public <T extends TcpClientProtocol> T request(FreeProtocolHandle<T> handle) throws ProtocolException{
        this.freeProtocolHandle = handle;
        if(this.getFreeProtocolHandle() == null) {
            throw new ProtocolException("协议业务对象不能为Null");
        }

        // 指定要执行的业务后, 必须指定超时时间
        validateTimeout(getTimeout());

        return (T) this.request();
    }

    public TcpClientProtocol request() throws ProtocolException {
        return this.sendRequest();
    }

    public TcpClientProtocol request(String host, int port) {

        return request();
    }

    protected void validateTimeout(long timeout) {
        if(timeout < 0) {
            throw new ProtocolException("超时时间(timeout)必须大于0(s)");
        }

        this.timeout = timeout;
    }

    @Override
    public final AbstractClientProtocol<C> buildResponseMessage() {
        try {
            // 只对成功的报文进行报文构建
            if(this.getExecStatus() == ExecStatus.success) {
                doBuildResponseMessage(responseMessage());
            }

            exec(IotClientBootstrap.businessFactory);
        } finally {
            if(isSyncRequest()) { // 如果是同步请求必须释放锁
                this.releaseLock();
            }
        }

        return this;
    }

    public final AbstractProtocol buildResponseMessage(C responseMessage) {
        this.responseMessage = responseMessage;
        return this.buildResponseMessage();
    }

    /**
     * @param responseMessage
     */
    public abstract void doBuildResponseMessage(C responseMessage);

    /**
     * 返回客户端
     * @return
     */
    public SocketClient getIotClient() {
        return IotClientBootstrap.getClient(requestMessage.getClass());
    }

    /**
     * 此客户端是否激活
     * @return
     */
    public boolean isActive() {
        return getIotClient().getChannel().isActive();
    }

    /**
     * 先和服务端尝试链接, 如果需要的话
     * @return
     */
    public Optional<SocketClientProtocol> activeIfNeed() {
        // 如果已经激活, 直接发送数据
        if (!this.isActive()) {
            // 没有激活, 先尝试激活
            try {
                getIotClient().doConnect(10);
            } catch (ProtocolException e) {
                return Optional.ofNullable(null);
            }

        }
        return Optional.of(this);
    }

    /**
     * 同步请求
     * @param timeout 同步超时时间
     * @return
     */
    public SocketClientProtocol<C> sync(long timeout) {
        validateTimeout(timeout);
        setDownLatch(new CountDownLatch(1));
        return this;
    }

    /**
     * 设置异步超时时间
     * @see com.iteaj.network.AbstractProtocolTimeoutManager 超时报文管理
     * @param timeout 超时时间
     * @return
     */
    public SocketClientProtocol timeout(long timeout) {
        validateTimeout(timeout);
        return this;
    }

    protected String getMessageId() {
        ClientMessage message = requestMessage();
        return message.getMessageId();
    }

    /**
     * 是否有业务处理器
     * @return
     */
    protected boolean isProtocolHandle() {
        return this.getFreeProtocolHandle() != null
                || this.getDefaultProtocolHandle() != null;
    }

    @Override
    public String relationKey() {
        return getMessageId();
    }

    public long getTimeout() {
        return timeout;
    }

    public FreeProtocolHandle getFreeProtocolHandle() {
        return freeProtocolHandle;
    }

    public ClientProtocolHandle getDefaultProtocolHandle() {
        if(defaultProtocolHandle == null) {
            defaultProtocolHandle = (ClientProtocolHandle) IotClientBootstrap
                    .businessFactory.getProtocolHandle(getClass());
        }

        return defaultProtocolHandle;
    }
}
