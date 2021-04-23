package com.iteaj.network.server.protocol;

import com.iteaj.network.*;
import com.iteaj.network.business.BusinessFactory;
import com.iteaj.network.client.AppClientSync;
import com.iteaj.network.client.AppServerProtocol;
import com.iteaj.network.client.app.AppClientMessage;
import com.iteaj.network.client.app.AppClientResponseBody;
import com.iteaj.network.client.app.AppClientUtil;
import com.iteaj.network.consts.ExecStatus;
import com.iteaj.network.server.AbstractServerProtocol;
import com.iteaj.network.server.manager.DevicePipelineManager;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import org.apache.commons.lang3.ArrayUtils;

import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * 用来声明此协议是有服务端主动向客户端发起的
 * @param <M>
 */
public abstract class ServerInitiativeProtocol<M extends AbstractMessage> extends
        AbstractServerProtocol<M> implements AppClientSync<ServerInitiativeProtocol> {

    // 默认超时时间10秒
    private long timeout = 10;
    private boolean clientStart;
    private AppServerProtocol serverProtocol;
    private FreeProtocolHandle freeProtocolHandle;

    public ServerInitiativeProtocol(String equipCode) {
        super(equipCode);
    }

    @Override
    public String getEquipCode() {
        final String equipCode = super.getEquipCode();
        if(equipCode != null) {
            return equipCode;
        }

        return requestMessage().getHead().getEquipCode();
    }

    @Override
    public AbstractProtocol exec(BusinessFactory factory) {
        // 先使用自定义处理器
        ProtocolHandle protocolService = getFreeProtocolHandle();

        // 如果没有声明自定义服务, 则使用和协议绑定的处理器
        if(protocolService == null) {
            protocolService = factory.getProtocolHandle(getClass());
        }

        return this.exec(protocolService);
    }

    /**
     * 构建请求报文
     * @return
     */
    public ServerInitiativeProtocol buildRequestMessage() {
        try {
            this.requestMessage = this.doBuildRequestMessage();
        } catch (IOException e) {
            logger.error("构建请求报文异常： {}", e.getMessage(), e);
            throw new ProtocolException("构建请求报文异常", e);
        }
        return this;
    }

    /**
     * 构建请求报文
     * @return
     */
    protected abstract M doBuildRequestMessage() throws IOException;

    /**
     * 对于平台主动向外请求的协议 由于构建响应报文必须等到响应报文的到来<br>
     *     所以此方法不能使用,请使用以下方法
     * @see #buildResponseMessage(AbstractMessage) 为响应的报文
     * @return
     */
    @Override
    public ServerInitiativeProtocol buildResponseMessage() {
        if(this.responseMessage == null)
            throw new ProtocolException("请设置设备端响应的报文");

        return this.buildResponseMessage(this.responseMessage);
    }

    /**
     *  通过响应的报文来构建响应协议
     * @param message
     * @return
     */
    public ServerInitiativeProtocol buildResponseMessage(M message) throws ProtocolException{
        try {
            this.responseMessage = resolverResponseMessage(message);

            if(logger.isDebugEnabled() && this.responseMessage != null) {
                Message.MessageHead head = this.responseMessage.getHead();
                String messageId = head != null ? head.getMessageId() : null;
                logger.debug("服务端主动协议 收到客户端响应 HASH: {} - 设备编号: {} - 协议类型: {} - messageId: {} - 响应报文: {}"
                        , hashCode(), getEquipCode(), protocolType().getType(), messageId, this.responseMessage());
            }
        } catch (Exception e) {
            throw new ProtocolException(e);
        }

        return this;
    }

    protected abstract M resolverResponseMessage(M message);

    @Override
    public boolean isSyncRequest() {
        return getDownLatch() != null;
    }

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
            if(null == requestMessage() || ArrayUtils.isEmpty(requestMessage().getMessage())) {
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
                setExecStatus(ExecStatus.断线);
                exec(this.getFreeProtocolHandle());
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
                    setExecStatus(ExecStatus.超时);
                    exec(IotServeBootstrap.getBusinessFactory());
                }

                return this;
            }

            return null;
        } catch (InterruptedException e) {
            throw new ProtocolException("执行中断", e);
        } catch (Exception e) {
            logger.error("平台请求客户端异常 HASH: {} - 设备编号: {} - 协议类型: {}", hashCode(), getEquipCode(), protocolType(), e);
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
    public AbstractProtocol exec(ProtocolHandle business) {
        try {
            Object respObject = null;
            if(business != null) {
                respObject = business.business(this);
            }

            // 验证是否需要响应报文给应用程序客户端
            if(isClientStart()) {
                this.appClientHandle(respObject);
            }
        } catch (Exception exception) {
            logger.error("执行业务异常： {}", exception.getMessage(), exception);
        } finally {

            //如果是同步调用必须释放锁
            releaseLock();

            return null;
        }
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
     * @see AppClientSync#appInitiativeProtocol() () 返回的值不为空, 说明需要响应调用的应用客户端
     * @param clientResp
     */
    protected void appClientHandle(Object clientResp) {
        final AppServerProtocol appServerProtocol = this.appInitiativeProtocol();

        if(appServerProtocol != null) {

            AppClientResponseBody responseBody;
            if(clientResp instanceof AppClientResponseBody) {
                responseBody = (AppClientResponseBody) clientResp;
                if(responseBody.getStatus() == null) {
                    responseBody.setStatus(getExecStatus());
                }

                if(responseBody.getReason() == null) {
                    responseBody.setReason("success");
                }
            } else {
                ExecStatus execStatus = getExecStatus();
                String reason = execStatus.desc;
                if(execStatus != ExecStatus.成功) {
                    String equipCode = getEquipCode();
                    if(execStatus == ExecStatus.断线) {
                        reason = "设备["+ equipCode +"]不在线";
                    } else if(execStatus == ExecStatus.超时) {
                        reason = "请求设备超时["+equipCode+"]";
                    }
                }

                responseBody = new AppClientResponseBody(reason, execStatus);
            }

            final AppClientMessage requestMessage = appServerProtocol.requestMessage();
            final String deviceSn = requestMessage.getDeviceSn();
            final Object tradeType = requestMessage.getHead().getTradeType();

            AppClientMessage<AppClientResponseBody> serverResponseMessage = AppClientUtil
                    .buildServerResponseMessage(requestMessage, responseBody);

            appServerProtocol.setResponseMessage(serverResponseMessage);
            ChannelFuture channelFuture = DevicePipelineManager.getInstance()
                    .writeAndFlush(appServerProtocol.getEquipCode(), appServerProtocol);
            channelFuture.addListener(future -> {
                String msg = future.isSuccess() ? "成功" : "失败";
                if(logger.isDebugEnabled()) {
                    logger.debug("平台响应应用客户端({}) HASH: {} - 客户设备: {} - 操作设备: {} - 操作协议: {}", msg
                            , hashCode(), appServerProtocol.getEquipCode(), deviceSn, tradeType);
                }
            });
        }
    }

    /**
     * @see com.iteaj.network.server.codec.DeviceProtocolEncoder
     * @return
     */
    @Override
    public boolean isRelation() {
        return getTimeout()>0 && relationKey() != null;
    }

    @Override
    public AppServerProtocol appInitiativeProtocol() {
        return this.serverProtocol;
    }

    @Override
    public ServerInitiativeProtocol<M> setAppInitiativeProtocol(AbstractServerProtocol protocol) {
        this.serverProtocol = (AppServerProtocol) protocol;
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
}
