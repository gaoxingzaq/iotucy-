package com.iteaj.network.server.protocol;

import com.iteaj.network.*;
import com.iteaj.network.business.BusinessFactory;
import com.iteaj.network.client.ClientProxySync;
import com.iteaj.network.client.ClientProxyServerProtocol;
import com.iteaj.network.proxy.ProxyServerMessage;
import com.iteaj.network.proxy.ProxyClientResponseBody;
import com.iteaj.network.consts.ExecStatus;
import com.iteaj.network.server.ServerSocketProtocol;
import com.iteaj.network.server.ServerMessage;
import com.iteaj.network.server.manager.DevicePipelineManager;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;

import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * 用来声明此协议是由服务端主动向客户端发起的
 * @param <M>
 */
public abstract class ServerInitiativeProtocol<M extends ServerMessage> extends
        ServerSocketProtocol<M> implements ClientProxySync<ServerInitiativeProtocol> {

    // 默认超时时间10秒
    private long timeout = 10;
    private boolean clientStart;

    private CountDownLatch downLatch; //同步锁
    private ClientProxyServerProtocol serverProtocol;
    private FreeProtocolHandle freeProtocolHandle;
    /** 协议回调状态 */
    private ExecStatus execStatus = ExecStatus.success;

    @Override
    public AbstractProtocol exec(BusinessFactory factory) {
        // 先使用自定义处理器
        ProtocolHandle protocolService = getProtocolHandle();
        if(protocolService != null && !isSyncRequest()) {
            return this.exec(protocolService);
        }

        return null;
    }

    /**
     * 构建请求报文
     * @return
     */
    public ServerInitiativeProtocol buildRequestMessage() {
        try {
            this.requestMessage = this.doBuildRequestMessage();
        } catch (IOException e) {
            throw new ProtocolException("构建请求报文异常", e);
        }
        return this;
    }

    /**
     * 构建服务端要请求客户端的报文
     * @return
     */
    protected abstract M doBuildRequestMessage() throws IOException;

    /**
     * 对于平台主动向外请求的协议 由于构建响应报文必须等到响应报文的到来<br>
     *     所以此方法不能使用,请使用以下方法
     * @see #setResponseMessage(AbstractMessage) 为响应的报文
     * @return
     */
    @Override
    public ServerInitiativeProtocol buildResponseMessage() {
        if(this.responseMessage() == null)
            throw new ProtocolException("请设置设备端响应的报文");

        try {
            doBuildResponseMessage(responseMessage());

            if(logger.isDebugEnabled() && this.responseMessage() != null) {
                Message.MessageHead head = this.responseMessage().getHead();
                String messageId = head != null ? head.getMessageId() : null;
                logger.debug("服务端主动协议 客户端响应平台 HASH: {} - 设备编号: {} - 协议类型: {} - messageId: {} - 响应报文: {}"
                        , hashCode(), getEquipCode(), protocolType().getType(), messageId, this.responseMessage());
            }
        } catch (Exception e) {
            throw new ProtocolException(e);
        } finally {
            // 释放锁
            releaseLock();
        }

        return this;
    }

    /**
     * 解析客户端响应给服务端的报文
     * @param message
     */
    protected abstract void doBuildResponseMessage(M message);

    /**
     * 用来做为将请求报文和响应报文进行关联的key
     * 默认用报文头的{@link com.iteaj.network.Message.MessageHead#getMessageId()}作为key
     * @return
     */
    public Object relationKey(){
        return requestMessage().getHead().getMessageId();
    }

    /**
     * 平台主动向外发起请求
     */
    public <P extends ServerInitiativeProtocol<M>> P request(FreeProtocolHandle<P> handle) throws ProtocolException {
        this.freeProtocolHandle = handle;
        return (P) request();
    }

    /**
     * 平台主动向外发起请求
     */
    public ServerInitiativeProtocol request() throws ProtocolException {
        try {
            this.buildRequestMessage();

            //构建完请求协议必须验证请求数据是否存在
            if(null == requestMessage()) {
                throw new IllegalStateException("不存在请求报文");
            }

            //获取设备管理器
            DeviceManager deviceManager = DevicePipelineManager.getInstance();

            if(null == deviceManager) {
                throw new IllegalStateException("找不到设备管理器: " + DeviceManager.class.getName());
            }

            //向设备写出协议信息
            ChannelFuture channelFuture = deviceManager.writeAndFlush(getEquipCode(), this);
            if(null == channelFuture){
                setExecStatus(ExecStatus.offline);
                exec(IotServeBootstrap.getBusinessFactory());
            } else {
                if(logger.isDebugEnabled()){
                    channelFuture.addListener((ChannelFutureListener) future -> {
                        String msg = future.isSuccess() ? "成功" : "失败";
                        logger.debug("服务端主动协议({}) HASH: {} - 设备编号: {}- 协议类型: {} - 请求报文: {}",
                                msg, hashCode(), getEquipCode(), protocolType(), requestMessage());
                    });
                }
            }

            /**
             * 同步请求阻塞线程等待
             * @see #getTimeout() 等待超时
             */
            if(isSyncRequest()) {
                boolean await = getDownLatch().await(getTimeout(), TimeUnit.SECONDS);
                if(!await) {
                    setExecStatus(ExecStatus.timeout);
                }

                ProtocolHandle protocolHandle = getProtocolHandle();
                if(protocolHandle != null) {
                    exec(protocolHandle);
                }

                return this;
            }

            return null;
        } catch (InterruptedException e) {
            throw new ProtocolException("执行中断", e);
        } catch (Exception e) {
            logger.error("平台请求客户端 请求异常 HASH: {} - 设备编号: {} - 协议类型: {}", hashCode(), getEquipCode(), protocolType(), e);
            if(e instanceof ProtocolException) {
                throw e;
            } else {
                throw new ProtocolException("请求异常", e);
            }
        }
    }

    /**
     * 同步调用, 调用的线程将阻塞, 直到超时或者设备响应
     * @see #releaseLock()
     * @param timeout 阻塞超时时间
     * @return
     */
    public ServerInitiativeProtocol sync(long timeout) {
        setDownLatch(new CountDownLatch(1));
        return timeout(timeout);
    }

    @Override
    public AbstractProtocol exec(ProtocolHandle handle) {
        Object respObject = null;
        if(handle != null) {
            respObject = handle.handle(this);
        }

        // 验证是否需要响应报文给应用程序客户端
        if(isClientStart()) {
            this.appClientHandle(respObject);
        }

        return null;
    }

    public boolean isClientStart() {
        return clientStart;
    }

    public ServerInitiativeProtocol setClientStart(boolean clientStart) {
        this.clientStart = clientStart;
        return this;
    }

    /**
     * @see #clientStart true 说明此次请求是由应用程序客户端发起的调用
     * @see ClientProxySync#appInitiativeProtocol() () 返回的值不为空, 说明需要响应调用的应用客户端
     * @param clientResp
     */
    protected void appClientHandle(Object clientResp) {
        final ClientProxyServerProtocol clientProxyServerProtocol = this.appInitiativeProtocol();

        if(clientProxyServerProtocol != null) {

            ProxyClientResponseBody responseBody;
            if(clientResp instanceof ProxyClientResponseBody) {
                responseBody = (ProxyClientResponseBody) clientResp;
                if(responseBody.getStatus() == null) {
                    responseBody.setStatus(getExecStatus());
                }

                if(responseBody.getReason() == null) {
                    responseBody.setReason("success");
                }
            } else {
                ExecStatus execStatus = getExecStatus();
                String reason = execStatus.desc;
                if(execStatus != ExecStatus.success) {
                    String equipCode = getEquipCode();
                    if(execStatus == ExecStatus.offline) {
                        reason = "device["+ equipCode +"] is offline";
                    } else if(execStatus == ExecStatus.timeout) {
                        reason = "timeout for device["+equipCode+"]";
                    }
                }

                responseBody = new ProxyClientResponseBody(reason, execStatus);
            }

            final ProxyServerMessage requestMessage = clientProxyServerProtocol.requestMessage();
            final String deviceSn = requestMessage.getDeviceSn();
            final Object tradeType = requestMessage.getHead().getTradeType();

            // todo 待处理
//            AppClientMessage<AppClientResponseBody> serverResponseMessage = AppClientUtil
//                    .buildServerResponseMessage(requestMessage, responseBody);
//
//            appServerProtocol.setResponseMessage(serverResponseMessage);
            ChannelFuture channelFuture = DevicePipelineManager.getInstance()
                    .writeAndFlush(clientProxyServerProtocol.getEquipCode(), clientProxyServerProtocol);
            channelFuture.addListener(future -> {
                String msg = future.isSuccess() ? "成功" : "失败";
                if(logger.isDebugEnabled()) {
                    logger.debug("平台响应应用客户端({}) HASH: {} - 客户端编号: {} - 操作编号: {} - 操作协议: {}", msg
                            , hashCode(), clientProxyServerProtocol.getEquipCode(), deviceSn, tradeType);
                }
            });
        }
    }
    protected ProtocolHandle getProtocolHandle() {
        ProtocolHandle protocolHandle = getFreeProtocolHandle();
        if(protocolHandle == null) {
            protocolHandle = IotServeBootstrap.getBusinessFactory().getProtocolHandle(getClass());
        }

        return protocolHandle;
    }

    /**
     * @see com.iteaj.network.server.codec.DeviceProtocolEncoder
     * @return
     */
    @Override
    public boolean isRelation() {
        return ClientProxySync.super.isRelation();
    }

    @Override
    public ClientProxyServerProtocol appInitiativeProtocol() {
        return this.serverProtocol;
    }

    @Override
    public ServerInitiativeProtocol<M> setAppInitiativeProtocol(ServerSocketProtocol protocol) {
        this.serverProtocol = (ClientProxyServerProtocol) protocol;
        return this;
    }

    public long getTimeout() {
        return timeout;
    }

    public FreeProtocolHandle getFreeProtocolHandle() {
        return freeProtocolHandle;
    }

    /**
     *  设置超时时间
     * @param timeout
     */
    public ServerInitiativeProtocol timeout(long timeout) {
        if(timeout < 0) {
            throw new ProtocolException("超时时间必须大于 0(s)");
        }

        this.timeout = timeout;
        return this;
    }

    @Override
    public abstract ProtocolType protocolType();

    public ExecStatus getExecStatus() {
        return execStatus;
    }

    public void setExecStatus(ExecStatus execStatus) {
        this.execStatus = execStatus;
    }

    /**
     * 是否进行同步请求处理,默认否
     * @return
     */
    public boolean isSyncRequest(){
        return getDownLatch() != null;
    }

    public void releaseLock() {
        if(isSyncRequest()) {
            getDownLatch().countDown();
        }
    }

    protected CountDownLatch getDownLatch() {
        return downLatch;
    }

    protected void setDownLatch(CountDownLatch downLatch) {
        this.downLatch = downLatch;
    }
}
