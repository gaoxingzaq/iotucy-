package com.iteaj.iot.server.protocol;

import com.iteaj.iot.IotServeBootstrap;
import com.iteaj.iot.ProtocolException;
import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.consts.ExecStatus;
import com.iteaj.iot.server.ServerMessage;
import com.iteaj.iot.server.SocketServerComponent;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;

import java.util.concurrent.TimeUnit;

/**
 * 服务端同步协议
 * @param <M>
 */
public abstract class ServerInitiativeSyncProtocol<M extends ServerMessage> extends ServerInitiativeProtocol<M>{

    @Override
    public void request() throws ProtocolException {
        try {
            this.buildRequestMessage();

            //构建完请求协议必须验证请求数据是否存在
            if(null == requestMessage()) {
                throw new IllegalArgumentException("不存在请求报文");
            }

            //获取客户端管理器
            SocketServerComponent component = IotServeBootstrap.getServerComponent(requestMessage().getClass());
            if(component == null) {
                throw new IllegalArgumentException("获取不到["+responseMessage().getClass().getSimpleName()+"]对应的组件");
            }

            Channel channel = component.getDeviceManager().find(getEquipCode());
            if(channel == null) {
                throw new IllegalStateException("无此设备或设备断线");
            }

            // 死锁校验
            syncDeadValidate(channel);

            // 同步请求处理
            syncRequestHandle(component, channel);

            /**
             * 由于rtu没办法拆分对应的报文会导致粘包, 所以对于同一客户端使用同步方式读取数据
             * 建议再采集设备数据的时候需要有一定的时间间隔(由于使用同步获取数据所以就算没有也不会出问题)
             */
            synchronized (channel) {
                //向客户端写出协议
                ChannelFuture channelFuture = component.writeAndFlush(getEquipCode(), this);
                if(null == channelFuture){ // 写出失败
                    setExecStatus(ExecStatus.offline);
                    exec(getProtocolHandle()); // 直接执行业务
                    return;
                } else {
                    if(logger.isDebugEnabled()){
                        channelFuture.addListener((ChannelFutureListener) future -> {
                            String msg = future.isSuccess() ? "成功" : "失败";
                            logger.debug("服务端主动协议({}) - 客户端编号: {}- 协议类型: {} - 请求报文: {}",
                                    msg, getEquipCode(), protocolType(), requestMessage());
                        });
                    }
                }

                /**
                 * 同步请求阻塞线程等待
                 * @see #getTimeout() 等待超时
                 */
                if(isSyncRequest()) {
                    boolean await = getDownLatch().await(getTimeout(), TimeUnit.MILLISECONDS);
                    if(!await) {
                        this.execTimeoutHandle(component);
                    }

                    // 不在主线程调用问题 https://gitee.com/iteaj/iot/issues/I517T3
                    // 不在主线程捕获问题 https://gitee.com/iteaj/iot/issues/I517Y0
                    // 构建响应报文
                    this.doBuildResponseMessage(responseMessage());

                    // 执行业务
                    exec(getProtocolHandle());
                }
            }

        } catch (InterruptedException e) {
            throw new ProtocolException(e, this);
        } catch (Exception e) {
            logger.error("平台请求客户端 请求异常 - 客户端编号: {} - 协议类型: {}", getEquipCode(), protocolType(), e);
            if(e instanceof ProtocolException) {
                throw e;
            } else {
                throw new ProtocolException("请求失败：" + e.getMessage(), e);
            }
        }
    }

    protected abstract void syncRequestHandle(SocketServerComponent component, Channel channel);

    @Override
    public abstract ProtocolType protocolType();
}
