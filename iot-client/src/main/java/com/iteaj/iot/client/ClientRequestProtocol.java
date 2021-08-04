package com.iteaj.iot.client;

import com.iteaj.network.*;
import com.iteaj.network.business.BusinessFactory;
import com.iteaj.network.client.*;
import com.iteaj.network.client.app.AppClientMessage;
import com.iteaj.network.client.app.AppClientResponseBody;
import com.iteaj.network.client.app.AppClientUtil;
import com.iteaj.network.consts.ExecStatus;
import com.iteaj.network.server.AbstractServerProtocol;
import io.netty.channel.ChannelFuture;
import org.springframework.lang.Nullable;

import java.nio.channels.ClosedChannelException;
import java.util.Optional;
import java.util.concurrent.*;

public abstract class ClientRequestProtocol<C extends ClientMessage> extends AbstractClientProtocol<C> implements ProtocolPreservable {

    private long timeout = 10; // 超时时间, 默认10秒
    private FreeProtocolHandle freeProtocolHandle; // 自定义协议处理器
    private ClientProtocolHandle defaultProtocolHandle; // 默认协议处理器

    @Override
    public C requestMessage() {
        return (C) super.requestMessage();
    }

    @Override
    public C responseMessage() {
        return (C) super.responseMessage();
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
                business.business(this);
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
    public ClientRequestProtocol buildRequestMessage() {
        this.requestMessage = doBuildRequestMessage();

        if(this.requestMessage == null) {
            throw new ProtocolException("构建请求报文失败");
        }

        if(this.requestMessage.getHead() == null) {
            throw new ProtocolException("没有设置报文头[MessageHeader]");
        }

        return this;
    }

    protected abstract C doBuildRequestMessage();

    /**
     * 平台主动向外发起请求
     * @return 只有在同步的时候{@link #sync(long)}会返回对象, 如果是异步返回 Null
     */
    protected <T extends ClientRequestProtocol> T sendRequest() throws ProtocolException {
        try {
            // 构建报文
            buildRequestMessage();

            IotNettyClient client = getIotNettyClient();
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
    public <T extends ClientRequestProtocol> T request(FreeProtocolHandle<T> handle) throws ProtocolException{
        this.freeProtocolHandle = handle;
        if(this.getFreeProtocolHandle() == null) {
            throw new ProtocolException("协议业务对象不能为Null");
        }

        // 指定要执行的业务后, 必须指定超时时间
        validateTimeout(getTimeout());

        return (T) this.request();
    }

    public ClientRequestProtocol request() throws ProtocolException {
        return this.sendRequest();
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

    public final AbstractProtocol buildResponseMessage(AbstractMessage responseMessage) {
        this.responseMessage = requestMessage;
        return this.buildResponseMessage();
    }

    /**
     * @param message 可能会为空
     */
    public abstract void doBuildResponseMessage(@Nullable C message);

    protected IotNettyClient getIotNettyClient() {
        return IotClientBootstrap.getClient(requestMessage.getClass());
    }

    /**
     * 此客户端是否激活
     * @return
     */
    public boolean isActive() {
        return getIotNettyClient().getChannel().isActive();
    }

    /**
     * 先和服务端尝试链接, 如果需要的话
     * @return
     */
    public Optional<ClientRequestProtocol> activeIfNeed() {
        // 如果已经激活, 直接发送数据
        if (!this.isActive()) {
            // 没有激活, 先尝试激活
            try {
                getIotNettyClient().doConnect(10);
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
    public ClientRequestProtocol sync(long timeout) {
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
    public ClientRequestProtocol timeout(long timeout) {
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
